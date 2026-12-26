package br.com.flyrpg.criacao;

import br.com.flyrpg.caracteristica.CaracteristicaService;
import br.com.flyrpg.caracteristica.CaracteristicasGuardadas;
import br.com.flyrpg.conteudo.ArquivoService;
import br.com.flyrpg.conteudo.ArquivoService.Trazido;
import br.com.flyrpg.conteudo.Conteudo;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.ConversorDeDados;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.conteudo.dto.ConteudoDto;
import br.com.flyrpg.conteudo.dto.PedidoDeConteudo;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.ClasseDoArquivo;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.Dados;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.ItemDoArquivo;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.MagiaDoArquivo;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.Peca;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.Vida;
import br.com.flyrpg.criacao.dto.PersonagemImportadoDto;
import br.com.flyrpg.inventario.CatalogoDeItens;
import br.com.flyrpg.inventario.InventarioService;
import br.com.flyrpg.inventario.dto.PedidoDeUso;
import br.com.flyrpg.magia.MagiaService;
import br.com.flyrpg.magia.dto.PedidoDeMagias;
import br.com.flyrpg.personagem.OrigemDoPersonagem;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.personagem.dto.PersonagemDto;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.Estado;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.Ganha;
import br.com.flyrpg.regras.dnd5e.CodigoProprio;
import br.com.flyrpg.regras.dnd5e.CriadorDePersonagem;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.ItemNoInventario;
import br.com.flyrpg.regras.dnd5e.Pericia;
import br.com.flyrpg.regras.dnd5e.PontosDeVida;
import br.com.flyrpg.regras.dnd5e.Subclasse;
import br.com.flyrpg.regras.dnd5e.Caracteristica.TipoDeEscolha;
import br.com.flyrpg.saber.SaberService;
import br.com.flyrpg.saber.dto.PedidoDeSaberes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.exc.UnrecognizedPropertyException;
import tools.jackson.databind.json.JsonMapper;

/**
 * Duplicar, exportar e importar o personagem inteiro.
 * O que vem de um arquivo passa pelas mesmas regras da tela: o que não serve fica para a pessoa escolher de novo.
 */
@Service
public class ArquivoDoPersonagemService {

    private static final String COPIA = " (cópia)";
    private static final int RECUSADAS_NO_MAXIMO = 20;

    private final PersonagemNoBanco banco;
    private final PersonagemService personagens;
    private final OrigemDoPersonagem origens;
    private final CaracteristicasGuardadas caracteristicas;
    private final CaracteristicaService escolhas;
    private final MagiaService magias;
    private final InventarioService inventarios;
    private final CatalogoDeItens catalogo;
    private final SaberService saberes;
    private final ConteudoService conteudos;
    private final ArquivoService arquivos;
    private final ConferenciaDoArquivo conferencia;
    private final TransactionTemplate transacao;
    private final JsonMapper leitor;

    public ArquivoDoPersonagemService(PersonagemNoBanco banco, PersonagemService personagens, OrigemDoPersonagem origens,
                                      CaracteristicasGuardadas caracteristicas,
                                      CaracteristicaService escolhas, MagiaService magias,
                                      InventarioService inventarios, CatalogoDeItens catalogo, SaberService saberes,
                                      ConteudoService conteudos, ArquivoService arquivos, ConferenciaDoArquivo conferencia,
                                      PlatformTransactionManager transacoes, JsonMapper json) {
        this.banco = banco;
        this.personagens = personagens;
        this.origens = origens;
        this.caracteristicas = caracteristicas;
        this.escolhas = escolhas;
        this.magias = magias;
        this.inventarios = inventarios;
        this.catalogo = catalogo;
        this.saberes = saberes;
        this.conteudos = conteudos;
        this.arquivos = arquivos;
        this.conferencia = conferencia;
        this.transacao = new TransactionTemplate(transacoes);
        // Um campo escrito errado sumiria em silêncio
        this.leitor = json.rebuild().enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
    }

    /** Uma cópia igual, fora de qualquer campanha. */
    @Transactional
    public PersonagemDto duplicar(long personagemId, long usuarioId, String nome) {
        personagens.doDono(personagemId, usuarioId);
        Dados dados = banco.ler(personagemId);
        String novo = nome == null || nome.isBlank() ? nomeDaCopia(dados.nome()) : nome.strip();
        if (novo.length() > CriadorDePersonagem.TAMANHO_MAXIMO_DO_NOME) {
            throw erro("O nome vai de 1 a " + CriadorDePersonagem.TAMANHO_MAXIMO_DO_NOME + " letras");
        }
        long id = banco.gravar(usuarioId, dados.comNome(novo));
        banco.copiarNiveisDesfaziveis(personagemId, id);
        return personagens.buscar(id, usuarioId);
    }

    /** "Thorin (cópia)", cortando o nome comprido para caber. */
    static String nomeDaCopia(String nome) {
        String base = nome.endsWith(COPIA) ? nome.substring(0, nome.length() - COPIA.length()) : nome;
        int cabe = CriadorDePersonagem.TAMANHO_MAXIMO_DO_NOME - COPIA.length();
        return (base.length() > cabe ? base.substring(0, cabe).strip() : base) + COPIA;
    }

    // ---------- Exportar ----------

    @Transactional
    public ArquivoDoPersonagem exportar(long personagemId, long usuarioId) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        Dados dados = banco.ler(personagemId);
        return new ArquivoDoPersonagem(dados, proprios(personagem, dados, usuarioId));
    }

    /** O que ele usa e não é do SRD. Só segue os códigos que as regras já conferiram um dia. */
    private List<Peca> proprios(PersonagemDnd5e personagem, Dados dados, long usuarioId) {
        Map<String, Conteudo> achados = new LinkedHashMap<>();
        juntar(achados, TipoDeConteudo.RACA, List.of(dados.raca()));
        juntar(achados, TipoDeConteudo.ANTECEDENTE, List.of(dados.antecedente()));
        juntar(achados, TipoDeConteudo.SUBCLASSE,
                dados.classes().stream().map(ClasseDoArquivo::subclasse).filter(java.util.Objects::nonNull).toList());
        juntar(achados, TipoDeConteudo.TALENTO, dados.talentos());

        List<String> itens = dados.itens().stream()
                .flatMap(i -> Arrays.stream(i.codigo().split(Item.SEPARADOR, 2))).toList();
        juntar(achados, TipoDeConteudo.ITEM, itens);
        // O que vem dentro de um pacote ele ainda não tem: só vai se esta pessoa pode ver
        achados.values().stream().filter(c -> c.getTipo() == TipoDeConteudo.ITEM).toList().stream()
                .flatMap(c -> conteudos.paraRegra(c, Item.class).conteudo().stream()).map(Item.Contido::codigo)
                .filter(codigo -> conteudos.visivel(TipoDeConteudo.ITEM, codigo, usuarioId).isPresent())
                .forEach(codigo -> juntar(achados, TipoDeConteudo.ITEM, List.of(codigo)));

        Set<String> citadas = new LinkedHashSet<>();
        achados.values().forEach(c -> citadas.addAll(conteudos.magiasCitadas(c)));
        dados.magias().stream().map(MagiaDoArquivo::magia).forEach(citadas::add);
        if (dados.concentrandoEm() != null) {
            citadas.add(dados.concentrandoEm());
        }
        caracteristicas.de(personagem).ganhas().stream().filter(g -> tipo(g) == TipoDeEscolha.MAGIA)
                .forEach(g -> citadas.addAll(g.escolhidas()));
        juntar(achados, TipoDeConteudo.MAGIA, citadas);

        return achados.values().stream().map(c -> new Peca(c.getTipo(), c.getCodigo(), c.getNome(), c.getFonte(),
                ArquivoService.semVazios(c.getDados()), c.getEfeitos())).toList();
    }

    private void juntar(Map<String, Conteudo> achados, TipoDeConteudo tipo, Collection<String> codigos) {
        List<String> proprios = codigos.stream().filter(c -> c.startsWith(CodigoProprio.PREFIXO)).distinct().toList();
        conteudos.emUso(tipo, proprios).forEach(c -> achados.putIfAbsent(tipo + ":" + c.getCodigo(), c));
    }

    private static TipoDeEscolha tipo(Ganha ganha) {
        return ganha.caracteristica().escolha() == null ? null : ganha.caracteristica().escolha().tipo();
    }

    // ---------- Importar ----------

    /** Uma parte que a regra não aceitou: a importação recomeça sem ela, e a pessoa fica sabendo. */
    private static final class ParteRecusada extends RuntimeException {

        private final String parte;

        private ParteRecusada(String parte, String aviso) {
            super(aviso);
            this.parte = parte;
        }
    }

    /**
     * Uma regra que recusa no meio desfaz a transação inteira. Então cada tentativa é uma transação nova,
     * sem o que já foi recusado: no fim, ou entrou tudo o que serve, ou nada.
     */
    public PersonagemImportadoDto importar(String texto, long usuarioId) {
        JsonNode raiz = arquivos.ler(texto);
        Dados dados = dados(raiz);
        conferencia.conferir(dados);
        List<JsonNode> pecas = new ArrayList<>();
        raiz.path("conteudos").forEach(pecas::add);

        Map<String, String> recusadas = new LinkedHashMap<>();
        while (true) {
            try {
                return transacao.execute(t -> montar(dados, pecas, usuarioId, recusadas));
            } catch (ParteRecusada e) {
                recusadas.put(e.parte, e.getMessage());
                if (recusadas.size() > RECUSADAS_NO_MAXIMO) {
                    throw new RegraVioladaException(List.copyOf(recusadas.values()));
                }
            }
        }
    }

    private PersonagemImportadoDto montar(Dados dados, List<JsonNode> pecas, long usuarioId, Map<String, String> recusadas) {
        Trazido trazido = arquivos.trazer(Sistema.DND_5E, pecas, usuarioId);
        List<String> avisos = new ArrayList<>();
        Dados meus = comOsMeusCodigos(dados, trazido, usuarioId, avisos);

        // Primeiro o que não depende de nada; depois cada parte passa pela regra da sua tela
        long id = banco.gravar(usuarioId, meus.semEscolhas());
        for (ItemDoArquivo item : meus.itens()) {
            if (item.emUso() || item.sintonizado()) {
                tentar(recusadas, "item " + item.codigo(), item.nome(), () -> inventarios.usar(id, usuarioId, item.codigo(),
                        new PedidoDeUso(item.emUso(), item.sintonizado())));
            }
        }
        PersonagemDnd5e personagem = personagens.doDono(id, usuarioId);
        escolher(personagem, usuarioId, meus, recusadas);
        for (String classe : meus.magias().stream().map(MagiaDoArquivo::classe).distinct().toList()) {
            tentar(recusadas, "magias " + classe, "Escolha as magias de novo", () -> magias.escolher(id, usuarioId, classe, new PedidoDeMagias(
                    daClasse(meus, classe, true), daClasse(meus, classe, false))));
        }
        saberes.escolher(id, usuarioId, new PedidoDeSaberes(meus.idiomas(), meus.ferramentas()));

        // Só agora a ficha está inteira, com tudo o que muda o PV máximo
        Vida vida = meus.vida();
        int maximo = personagem.getCondicoes().pvMaximoCom(personagens.calcularFicha(personagem).pvMaximo());
        personagem.guardar(new PontosDeVida(Math.min(vida.pv(), maximo), vida.temporarios(), vida.sucessos(), vida.falhas(),
                vida.morto()));
        avisos.addAll(recusadas.values());
        return new PersonagemImportadoDto(personagens.mostrar(personagem),
                trazido.importacao().criados().stream().map(ConteudoDto::nome).toList(), avisos);
    }

    private Dados dados(JsonNode raiz) {
        if (!raiz.path("personagem").isObject()) {
            throw erro(raiz.has("conteudos")
                    ? "Este arquivo é de conteúdo, não de personagem. Importe no lugar onde você criou esse conteúdo"
                    : "Não achei o personagem no arquivo. Use um arquivo exportado pela ficha");
        }
        if (raiz.path("versao").asInt(0) > ArquivoDoPersonagem.VERSAO) {
            throw erro("O arquivo é de uma versão mais nova do FlyRPG");
        }
        if (temNuloEmLista(raiz.get("personagem"))) {
            throw erro("Uma das listas do personagem tem um valor vazio (null)");
        }
        try {
            return leitor.treeToValue(raiz.get("personagem"), Dados.class);
        } catch (UnrecognizedPropertyException e) {
            throw erro("O campo \"" + e.getPropertyName() + "\" não existe");
        } catch (JacksonException e) {
            throw erro(ConversorDeDados.motivo(e));
        }
    }

    private static boolean temNuloEmLista(JsonNode no) {
        for (JsonNode dentro : no) {
            if ((no.isArray() && dentro.isNull()) || temNuloEmLista(dentro)) {
                return true;
            }
        }
        return false;
    }

    /** Troca os códigos de quem exportou pelos desta conta. Sem raça ou antecedente não há personagem; o resto vira aviso. */
    private Dados comOsMeusCodigos(Dados d, Trazido trazido, long usuarioId, List<String> avisos) {
        List<String> erros = new ArrayList<>();
        String raca = trazido.traduzir(TipoDeConteudo.RACA, d.raca());
        if (origens.racaVisivel(raca, usuarioId).isEmpty()) {
            erros.add("A raça \"" + d.raca() + "\" não existe e não veio no arquivo");
        }
        String antecedente = trazido.traduzir(TipoDeConteudo.ANTECEDENTE, d.antecedente());
        if (origens.antecedenteVisivel(antecedente, usuarioId).isEmpty()) {
            erros.add("O antecedente \"" + d.antecedente() + "\" não existe e não veio no arquivo");
        }
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }

        List<ClasseDoArquivo> classes = d.classes().stream().map(c -> new ClasseDoArquivo(c.classe(), c.nivel(),
                subclasse(c, trazido, usuarioId, avisos), c.dadosDeVidaGastos())).toList();
        Set<String> talentos = new HashSet<>();
        for (String talento : d.talentos()) {
            String codigo = trazido.traduzir(TipoDeConteudo.TALENTO, talento);
            if (conteudos.visivel(TipoDeConteudo.TALENTO, codigo, usuarioId).isPresent()) {
                talentos.add(codigo);
            } else {
                avisos.add("O talento \"" + talento + "\" não existe e ficou de fora");
            }
        }

        Map<String, List<String>> escolhas = new LinkedHashMap<>();
        d.escolhas().forEach((chave, opcoes) -> escolhas.put(chave(chave, trazido),
                opcoes.stream().map(o -> trazido.traduzir(TipoDeConteudo.MAGIA, o)).distinct().toList()));
        List<ArquivoDoPersonagem.Uso> usos = d.usos().stream()
                .map(u -> new ArquivoDoPersonagem.Uso(chave(u.caracteristica(), trazido), u.gastos(), u.ativa())).toList();
        List<MagiaDoArquivo> magiasDele = d.magias().stream()
                .map(m -> new MagiaDoArquivo(m.classe(), trazido.traduzir(TipoDeConteudo.MAGIA, m.magia()), m.truque())).toList();
        String concentrando = d.concentrandoEm() == null ? null : trazido.traduzir(TipoDeConteudo.MAGIA, d.concentrandoEm());
        if (concentrando != null && !conteudos.magias(List.of(concentrando), Set.of(), usuarioId).containsKey(concentrando)) {
            concentrando = null;
        }
        return new Dados(d.nome().strip(), raca, antecedente, classes, d.atributos(), d.pvBase(), d.vida(), d.moedas(),
                d.avanco(), d.xp(), d.inspiracao(), d.caracteristicasNaConta(), d.pericias(), talentos, d.idiomas(),
                d.ferramentas(), escolhas, usos, magiasDele, d.espacosGastos(), concentrando,
                itens(d, trazido, usuarioId, avisos), d.diario(), d.retrato());
    }

    private String subclasse(ClasseDoArquivo c, Trazido trazido, long usuarioId, List<String> avisos) {
        if (c.subclasse() == null) {
            return null;
        }
        String codigo = trazido.traduzir(TipoDeConteudo.SUBCLASSE, c.subclasse());
        boolean serve = conteudos.visivel(TipoDeConteudo.SUBCLASSE, codigo, usuarioId)
                .map(s -> conteudos.paraRegra(s, Subclasse.class)).filter(s -> s.classe().equals(c.classe())).isPresent()
                && conferencia.jaEscolheSubclasse(c);
        if (!serve) {
            avisos.add("A subclasse \"" + c.subclasse() + "\" não serve aqui: escolha de novo na ficha");
        }
        return serve ? codigo : null;
    }

    /** "proprio-circulo-do-sal/marcas" muda junto com o código da subclasse. */
    private static String chave(String chave, Trazido trazido) {
        return Arrays.stream(chave.split("/")).map(parte -> List.of(TipoDeConteudo.SUBCLASSE, TipoDeConteudo.TALENTO,
                        TipoDeConteudo.RACA, TipoDeConteudo.ANTECEDENTE, TipoDeConteudo.MAGIA).stream()
                .map(tipo -> trazido.traduzir(tipo, parte)).filter(t -> !t.equals(parte)).findFirst().orElse(parte))
                .collect(Collectors.joining("/"));
    }

    private List<ItemDoArquivo> itens(Dados d, Trazido trazido, long usuarioId, List<String> avisos) {
        Map<String, ItemDoArquivo> prontos = new LinkedHashMap<>();
        for (ItemDoArquivo veio : d.itens()) {
            String codigo = Arrays.stream(veio.codigo().split(Item.SEPARADOR, 2))
                    .map(parte -> trazido.traduzir(TipoDeConteudo.ITEM, parte)).collect(Collectors.joining(Item.SEPARADOR));
            Optional<ItemNoInventario> achado;
            try {
                achado = catalogo.paraGanhar(codigo, usuarioId).map(i -> ItemNoInventario.de(i, veio.quantidade()));
            } catch (RegraVioladaException e) {
                avisos.add(veio.nome() + " ficou de fora: " + e.getMessage());
                continue;
            }
            if (achado.isEmpty() && !veio.codigo().startsWith(CodigoProprio.PREFIXO)) {
                avisos.add(veio.nome() + " ficou de fora: esse item não existe no catálogo (" + veio.codigo() + ")");
                continue;
            }
            ItemNoInventario item = achado.orElseGet(() -> soComNomeEPeso(veio, usuarioId, avisos));
            prontos.merge(item.codigo(), new ItemDoArquivo(item.codigo(), item.nome(), item.categoria(),
                        item.pesoUnitarioEmLibras(), item.quantidade(), veio.emUso(), veio.sintonizado(), veio.cargasGastas()),
                        (um, outro) -> new ItemDoArquivo(um.codigo(), um.nome(), um.categoria(), um.pesoEmLibras(),
                                Math.addExact(um.quantidade(), outro.quantidade()), um.emUso() || outro.emUso(),
                                um.sintonizado() || outro.sintonizado(), um.cargasGastas() + outro.cargasGastas()));
        }
        return List.copyOf(prontos.values());
    }

    /** Um item antigo, de antes de ter dados no banco: guarda o que a mochila sabia dele. */
    private ItemNoInventario soComNomeEPeso(ItemDoArquivo veio, long usuarioId, List<String> avisos) {
        Conteudo criado = conteudos.guardar(usuarioId, TipoDeConteudo.ITEM, new PedidoDeConteudo(veio.nome(), null,
                Map.of("pesoEmLibras", veio.pesoEmLibras()), null));
        avisos.add(veio.nome() + " veio só com o nome e o peso");
        return ItemNoInventario.de(conteudos.paraRegra(criado, Item.class), veio.quantidade());
    }

    private static Set<String> daClasse(Dados dados, String classe, boolean truques) {
        return dados.magias().stream().filter(m -> m.classe().equals(classe) && m.truque() == truques)
                .map(MagiaDoArquivo::magia).collect(Collectors.toSet());
    }

    /** Põe as escolhas das características, e tira as que a regra não aceita. */
    private void escolher(PersonagemDnd5e personagem, long usuarioId, Dados dados, Map<String, String> recusadas) {
        CaracteristicasDoPersonagem vazias = caracteristicas.de(personagem);
        Map<String, Integer> gastos = new HashMap<>();
        Set<String> ativas = new HashSet<>();
        for (ArquivoDoPersonagem.Uso uso : dados.usos()) {
            if (uso.gastos() > 0) {
                gastos.put(uso.caracteristica(), uso.gastos());
            }
            if (uso.ativa()) {
                ativas.add(uso.caracteristica());
            }
        }
        // Um código que não é perícia quebraria a conta da ficha: sai antes de tudo
        Map<String, List<String>> lidas = new HashMap<>(dados.escolhas());
        CaracteristicasDoPersonagem todas = com(vazias, personagem, lidas, gastos, ativas);
        Set<String> pericias = Arrays.stream(Pericia.values()).map(Enum::name).collect(Collectors.toSet());
        pericias.add(CaracteristicasDoPersonagem.FERRAMENTAS_DE_LADRAO);
        todas.ganhas().stream().filter(g -> tipo(g) == TipoDeEscolha.PERICIA || tipo(g) == TipoDeEscolha.ESPECIALIZACAO)
                .forEach(g -> lidas.computeIfPresent(g.chave(), (c, opcoes) -> opcoes.stream().filter(pericias::contains).toList()));
        lidas.keySet().removeIf(chave -> recusadas.containsKey(semSorteio("escolha " + chave)));
        lidas.keySet().retainAll(todas.ganhas().stream().map(Ganha::chave).collect(Collectors.toSet()));
        caracteristicas.guardar(personagem, com(vazias, personagem, lidas, gastos, ativas));

        for (Ganha ganha : caracteristicas.de(personagem).ganhas()) {
            if (!ganha.escolhidas().isEmpty()) {
                tentar(recusadas, "escolha " + ganha.chave(), "Escolha de novo: " + ganha.caracteristica().nome(),
                        () -> escolhas.escolher(personagem.getId(), usuarioId, ganha.chave(), ganha.escolhidas()));
            }
        }
    }

    private static CaracteristicasDoPersonagem com(CaracteristicasDoPersonagem atuais, PersonagemDnd5e personagem,
                                                    Map<String, List<String>> escolhas, Map<String, Integer> gastos,
                                                    Set<String> ativas) {
        return new CaracteristicasDoPersonagem(atuais.origens(), new Estado(escolhas, gastos, ativas),
                personagem.isCaracteristicasNaConta());
    }

    /** O final sorteado de um código próprio muda a cada tentativa. */
    private static String semSorteio(String codigo) {
        return codigo.replaceAll("-[0-9a-f]{8}(?=[/:]|$)", "");
    }

    private static void tentar(Map<String, String> recusadas, String qual, String oQue, Runnable acao) {
        String parte = semSorteio(qual);
        if (recusadas.containsKey(parte)) {
            return;
        }
        try {
            acao.run();
        } catch (RegraVioladaException e) {
            throw new ParteRecusada(parte, oQue + " (" + e.getMessage() + ")");
        }
    }

    private static RegraVioladaException erro(String motivo) {
        return new RegraVioladaException(List.of(motivo));
    }
}
