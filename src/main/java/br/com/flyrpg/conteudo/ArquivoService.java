package br.com.flyrpg.conteudo;

import br.com.flyrpg.conteudo.dto.ArquivoDeConteudo;
import br.com.flyrpg.conteudo.dto.ArquivoDeConteudo.Peca;
import br.com.flyrpg.conteudo.dto.ConteudoDto;
import br.com.flyrpg.conteudo.dto.ImportacaoDto;
import br.com.flyrpg.conteudo.dto.PedidoDeConteudo;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.dnd5e.CodigoProprio;
import br.com.flyrpg.regras.dnd5e.Magia;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.UnaryOperator;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.core.StreamReadFeature;
import tools.jackson.core.TokenStreamLocation;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/** Leva o conteúdo de alguém para um arquivo e traz de volta. Ou entra tudo, ou não entra nada. */
@Service
public class ArquivoService {

    static final int MAXIMO_DE_PECAS = 300;
    /** O que um personagem de cada sistema usa. O que é citado pelos outros vem primeiro. */
    private static final Map<Sistema, List<TipoDeConteudo>> ORDEM_DE_CHEGADA = Map.of(
            Sistema.DND_5E, List.of(TipoDeConteudo.MAGIA, TipoDeConteudo.ITEM,
                    TipoDeConteudo.RACA, TipoDeConteudo.ANTECEDENTE, TipoDeConteudo.SUBCLASSE, TipoDeConteudo.TALENTO),
            Sistema.OP, List.of(TipoDeConteudo.ORIGEM, TipoDeConteudo.PODER, TipoDeConteudo.TRILHA, TipoDeConteudo.RITUAL,
                    TipoDeConteudo.ARMA, TipoDeConteudo.EQUIPAMENTO));
    private static final int MAXIMO_DE_LETRAS = 5_000_000;
    private static final int MAXIMO_DE_ERROS = 30;
    private static final Set<String> CAMPOS_DA_PECA = Set.of("tipo", "nome", "fonte", "dados", "efeitos");

    private final ConteudoService conteudos;
    private final ConteudoRepository repositorio;
    private final Validator validador;
    private final JsonMapper json;
    /** Dois campos iguais no mesmo lugar são um engano: o segundo apagaria o primeiro sem avisar. */
    private final JsonMapper leitor;

    public ArquivoService(ConteudoService conteudos, ConteudoRepository repositorio, Validator validador, JsonMapper json) {
        this.conteudos = conteudos;
        this.repositorio = repositorio;
        this.validador = validador;
        this.json = json;
        this.leitor = json.rebuild().enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
                .enable(StreamReadFeature.INCLUDE_SOURCE_IN_LOCATION).build();
    }

    /** Só o que é da pessoa: o SRD todo mundo já tem, e o da campanha é de quem criou. */
    @Transactional(readOnly = true)
    public ArquivoDeConteudo exportar(TipoDeConteudo tipo, long usuarioId) {
        return new ArquivoDeConteudo(repositorio.meus(tipo, usuarioId).stream().map(ArquivoService::peca).toList());
    }

    @Transactional(readOnly = true)
    public ArquivoDeConteudo exportar(long id, long usuarioId) {
        return new ArquivoDeConteudo(List.of(peca(conteudos.doDono(id, usuarioId))));
    }

    /** Um arquivo pronto para trocar os valores e importar, com um exemplo inventado. */
    public JsonNode modelo(TipoDeConteudo tipo) {
        conteudos.formato(tipo);
        String caminho = "modelos/" + tipo.name().toLowerCase(Locale.ROOT) + ".json";
        try (InputStream arquivo = new ClassPathResource(caminho).getInputStream()) {
            return json.readTree(arquivo);
        } catch (IOException e) {
            throw new IllegalStateException("Falta o modelo " + caminho, e);
        }
    }

    @Transactional
    public ImportacaoDto importar(TipoDeConteudo tipo, String texto, long usuarioId) {
        List<JsonNode> pecas = pecas(ler(texto));
        Set<String> tenho = new HashSet<>();
        repositorio.meus(tipo, usuarioId).forEach(c -> tenho.add(c.getNome().toLowerCase(Locale.ROOT)));

        List<String> erros = new ArrayList<>();
        List<ConteudoDto> criados = new ArrayList<>();
        List<String> jaTinha = new ArrayList<>();
        for (int i = 0; i < pecas.size(); i++) {
            String onde = onde(i, pecas);
            try {
                PedidoDeConteudo pedido = comMinhasMagias(pedido(tipo, pecas.get(i)), usuarioId);
                if (!tenho.add(pedido.nome().toLowerCase(Locale.ROOT))) {
                    jaTinha.add(pedido.nome());
                    continue;
                }
                Conteudo criado = conteudos.guardar(usuarioId, tipo, pedido);
                ConteudoDto visto = conteudos.mostrar(criado, usuarioId);
                conferirCampos("dados", pedido.dados(), visto.dados());
                criados.add(visto);
            } catch (RegraVioladaException e) {
                e.erros().forEach(erro -> erros.add(onde + erro));
            }
        }
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros.size() <= MAXIMO_DE_ERROS ? erros
                    : comResto(erros.subList(0, MAXIMO_DE_ERROS), erros.size() - MAXIMO_DE_ERROS));
        }
        return new ImportacaoDto(criados, jaTinha);
    }

    // ---------- O que um personagem usa ----------

    /**
     * O conteúdo próprio que veio junto de um personagem, com os códigos de quem exportou.
     *
     * @param codigos tipo → código no arquivo → código nesta conta
     */
    public record Trazido(Map<TipoDeConteudo, Map<String, String>> codigos, ImportacaoDto importacao) {

        /** O código nesta conta; o do SRD é igual em todas. */
        public String traduzir(TipoDeConteudo tipo, String codigo) {
            return codigos.getOrDefault(tipo, Map.of()).getOrDefault(codigo, codigo);
        }
    }

    /**
     * Traz as peças citadas por um personagem. Quem já tem uma com o mesmo nome continua com a sua.
     * As magias e os itens entram antes: as outras peças podem citar os códigos deles.
     */
    @Transactional
    public Trazido trazer(Sistema sistema, List<JsonNode> pecas, long usuarioId) {
        if (pecas.size() > MAXIMO_DE_PECAS) {
            throw erro("O personagem pode trazer até " + MAXIMO_DE_PECAS + " conteúdos, e o arquivo tem " + pecas.size());
        }
        List<String> erros = new ArrayList<>();
        List<ConteudoDto> criados = new ArrayList<>();
        List<String> jaTinha = new ArrayList<>();
        Trazido trazido = new Trazido(new EnumMap<>(TipoDeConteudo.class), new ImportacaoDto(criados, jaTinha));
        for (TipoDeConteudo tipo : ORDEM_DE_CHEGADA.get(sistema)) {
            Map<String, Conteudo> meus = new HashMap<>();
            repositorio.meus(tipo, usuarioId).forEach(c -> meus.putIfAbsent(c.getNome().toLowerCase(Locale.ROOT), c));
            Map<String, String> codigos = new HashMap<>();
            for (JsonNode peca : pecas) {
                if (!peca.isObject() || !tipo.name().equals(peca.path("tipo").asString(""))) {
                    continue;
                }
                String nome = peca.path("nome").asString("?");
                try {
                    ObjectNode semCodigo = ((ObjectNode) peca).deepCopy();
                    String codigo = semCodigo.path("codigo").asString("");
                    semCodigo.remove("codigo");
                    if (!codigo.startsWith(CodigoProprio.PREFIXO)) {
                        throw erro("falta o código, que começa com " + CodigoProprio.PREFIXO);
                    }
                    PedidoDeConteudo pedido = pedido(tipo, semCodigo);
                    // O mesmo de antes (importar na própria conta, ou alguém da mesma campanha), ou um meu de mesmo nome
                    Conteudo meu = conteudos.visivel(tipo, codigo, usuarioId)
                            .filter(c -> c.getNome().equalsIgnoreCase(pedido.nome()))
                            .orElseGet(() -> meus.get(pedido.nome().toLowerCase(Locale.ROOT)));
                    if (meu == null) {
                        PedidoDeConteudo traduzido = comOsMeusCodigos(pedido, trazido);
                        meu = conteudos.guardar(usuarioId, tipo, traduzido);
                        ConteudoDto visto = conteudos.mostrar(meu, usuarioId);
                        conferirCampos("dados", traduzido.dados(), visto.dados());
                        meus.put(pedido.nome().toLowerCase(Locale.ROOT), meu);
                        criados.add(visto);
                    } else {
                        jaTinha.add(pedido.nome());
                    }
                    codigos.put(codigo, meu.getCodigo());
                } catch (RegraVioladaException e) {
                    e.erros().forEach(erro -> erros.add(nome + ": " + erro));
                }
            }
            trazido.codigos().put(tipo, codigos);
        }
        for (JsonNode peca : pecas) {
            String tipo = peca.path("tipo").asString("");
            if (ORDEM_DE_CHEGADA.get(sistema).stream().noneMatch(t -> t.name().equals(tipo))) {
                erros.add(peca.path("nome").asString("?") + ": um personagem não usa conteúdo do tipo \"" + tipo + "\"");
            }
        }
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }
        return trazido;
    }

    private static PedidoDeConteudo comOsMeusCodigos(PedidoDeConteudo pedido, Trazido trazido) {
        @SuppressWarnings("unchecked")
        Map<String, Object> dados = (Map<String, Object>) trocarTextos(pedido.dados(), texto -> {
            String magia = trazido.traduzir(TipoDeConteudo.MAGIA, texto);
            return magia.equals(texto) ? trazido.traduzir(TipoDeConteudo.ITEM, texto) : magia;
        });
        return new PedidoDeConteudo(pedido.nome(), pedido.fonte(), dados, pedido.efeitos());
    }

    // ---------- Ler o arquivo ----------

    /** O JSON do arquivo, com o erro em português e a linha onde está. */
    public JsonNode ler(String texto) {
        if (texto == null || texto.isBlank()) {
            throw erro("O arquivo está vazio");
        }
        if (texto.length() > MAXIMO_DE_LETRAS) {
            throw erro("O arquivo é grande demais: o máximo é 5 MB");
        }
        try {
            // O Bloco de Notas pode deixar uma marca invisível no começo
            return leitor.readTree(texto.startsWith("\uFEFF") ? texto.substring(1) : texto);
        } catch (JacksonException e) {
            TokenStreamLocation local = e.getLocation();
            boolean repetido = e.getOriginalMessage() != null && e.getOriginalMessage().startsWith("Duplicate");
            throw erro("O arquivo não está certo" + (local == null ? "" : " na linha " + local.getLineNr()
                    + ", coluna " + local.getColumnNr()) + (repetido ? ": um campo aparece duas vezes"
                    : ": falta ou sobra uma vírgula, aspas ou chave por ali"));
        }
    }

    /** Aceita o arquivo exportado, só a lista, ou um conteúdo sozinho. */
    private static List<JsonNode> pecas(JsonNode raiz) {
        JsonNode lista = raiz.isObject() && raiz.has("conteudos") ? raiz.get("conteudos") : raiz;
        if (raiz.has("versao") && raiz.get("versao").asInt(0) > ArquivoDeConteudo.VERSAO) {
            throw erro("O arquivo é de uma versão mais nova do FlyRPG");
        }
        List<JsonNode> pecas = new ArrayList<>();
        if (lista.isArray()) {
            lista.forEach(pecas::add);
        } else if (lista.isObject() && lista.has("nome")) {
            pecas.add(lista);
        } else {
            throw erro("Não achei a lista \"conteudos\" no arquivo. Baixe o modelo para ver como é");
        }
        if (pecas.isEmpty()) {
            throw erro("A lista \"conteudos\" está vazia");
        }
        if (pecas.size() > MAXIMO_DE_PECAS) {
            throw erro("Dá para importar até " + MAXIMO_DE_PECAS + " por vez, e o arquivo tem " + pecas.size());
        }
        return pecas;
    }

    private PedidoDeConteudo pedido(TipoDeConteudo tipo, JsonNode peca) {
        if (!peca.isObject()) {
            throw erro("precisa estar entre chaves, com nome e dados");
        }
        if (peca.hasNonNull("tipo") && !tipo.name().equals(peca.get("tipo").asString(""))) {
            throw erro("é do tipo " + peca.get("tipo").asString("?") + ", e esta lista é de " + tipo
                    + ". Importe na lista certa");
        }
        List<String> aMais = peca.propertyNames().stream().filter(c -> !CAMPOS_DA_PECA.contains(c)).sorted()
                .map(c -> "O campo \"" + c + "\" não existe").toList();
        if (!aMais.isEmpty()) {
            throw new RegraVioladaException(aMais);
        }
        PedidoDeConteudo pedido;
        try {
            pedido = json.treeToValue(peca, PedidoDeConteudo.class);
        } catch (JacksonException e) {
            throw erro(ConversorDeDados.motivo(e));
        }
        Set<ConstraintViolation<PedidoDeConteudo>> violacoes = validador.validate(pedido);
        if (!violacoes.isEmpty()) {
            throw new RegraVioladaException(violacoes.stream().map(ConstraintViolation::getMessage).distinct().sorted().toList());
        }
        return pedido;
    }

    /**
     * O código de uma magia própria muda de uma conta para outra. O arquivo cita o código de quem exportou:
     * aqui ele vira o da magia com o mesmo nome que esta pessoa vê.
     */
    private PedidoDeConteudo comMinhasMagias(PedidoDeConteudo pedido, long usuarioId) {
        if (!citaMagiaPropria(pedido.dados())) {
            return pedido;
        }
        Set<String> vejo = new HashSet<>();
        Map<String, String> peloNome = new HashMap<>();
        for (Magia magia : conteudos.magiasVisiveis(usuarioId)) {
            vejo.add(magia.codigo());
            peloNome.putIfAbsent(CodigoProprio.de(magia.nome()), magia.codigo());
        }
        Object dados = trocarTextos(pedido.dados(), texto -> vejo.contains(texto) || !texto.startsWith(CodigoProprio.PREFIXO)
                ? texto : peloNome.getOrDefault(texto.replaceAll("-[0-9a-f]{8}$", ""), texto));
        @SuppressWarnings("unchecked")
        Map<String, Object> traduzidos = (Map<String, Object>) dados;
        return new PedidoDeConteudo(pedido.nome(), pedido.fonte(), traduzidos, pedido.efeitos());
    }

    private static boolean citaMagiaPropria(Object valor) {
        return switch (valor) {
            case Map<?, ?> campos -> campos.values().stream().anyMatch(ArquivoService::citaMagiaPropria);
            case List<?> lista -> lista.stream().anyMatch(ArquivoService::citaMagiaPropria);
            case String texto -> texto.startsWith(CodigoProprio.PREFIXO);
            case null, default -> false;
        };
    }

    private static Object trocarTextos(Object valor, UnaryOperator<String> troca) {
        if (valor instanceof Map<?, ?> campos) {
            Map<Object, Object> copia = new LinkedHashMap<>();
            campos.forEach((campo, dentro) -> copia.put(campo, trocarTextos(dentro, troca)));
            return copia;
        }
        if (valor instanceof List<?> lista) {
            List<Object> copia = new ArrayList<>();
            lista.forEach(dentro -> copia.add(trocarTextos(dentro, troca)));
            return copia;
        }
        return valor instanceof String texto ? troca.apply(texto) : valor;
    }

    /** Um campo escrito errado sumiria em silêncio: melhor dizer qual. Compara com o que foi guardado. */
    private static void conferirCampos(String onde, Map<String, Object> vieram, Object guardado) {
        Set<String> erros = new TreeSet<>();
        procurarAMais(onde, vieram, guardado, erros);
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(List.copyOf(erros));
        }
    }

    private static void procurarAMais(String onde, Object veio, Object guardado, Set<String> erros) {
        if (veio instanceof Map<?, ?> campos && guardado instanceof Map<?, ?> existem) {
            campos.forEach((campo, valor) -> {
                if (valor != null && !existem.containsKey(campo)) {
                    erros.add("Em \"" + onde + "\", o campo \"" + campo + "\" não existe");
                } else {
                    procurarAMais((String) campo, valor, existem.get(campo), erros);
                }
            });
        } else if (veio instanceof List<?> lista && guardado instanceof List<?> guardada && lista.size() == guardada.size()) {
            for (int i = 0; i < lista.size(); i++) {
                procurarAMais(onde, lista.get(i), guardada.get(i), erros);
            }
        }
    }

    private static String onde(int indice, List<JsonNode> pecas) {
        JsonNode peca = pecas.get(indice);
        String nome = peca.isObject() && peca.hasNonNull("nome") ? " (" + peca.get("nome").asString("") + ")" : "";
        return (indice + 1) + "º" + nome + ": ";
    }

    private static List<String> comResto(List<String> primeiros, int resto) {
        List<String> todos = new ArrayList<>(primeiros);
        todos.add("E mais " + resto + (resto == 1 ? " erro" : " erros"));
        return todos;
    }

    private static Peca peca(Conteudo c) {
        return new Peca(c.getTipo(), c.getNome(), c.getFonte(), semVazios(c.getDados()), c.getEfeitos());
    }

    /** Sem os campos nulos, o arquivo fica curto para ler e mudar à mão. */
    public static Map<String, Object> semVazios(Map<String, Object> dados) {
        Map<String, Object> copia = new LinkedHashMap<>(dados);
        copia.values().removeIf(Objects::isNull);
        return copia;
    }

    private static RegraVioladaException erro(String motivo) {
        return new RegraVioladaException(List.of(motivo));
    }
}
