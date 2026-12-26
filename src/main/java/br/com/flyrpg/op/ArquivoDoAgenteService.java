package br.com.flyrpg.op;

import br.com.flyrpg.conteudo.ArquivoService;
import br.com.flyrpg.conteudo.ConversorDeDados;
import br.com.flyrpg.op.dto.AgenteDto;
import br.com.flyrpg.op.dto.AgenteImportadoDto;
import br.com.flyrpg.op.dto.ArquivoDoAgente;
import br.com.flyrpg.op.dto.ArquivoDoAgente.Dados;
import br.com.flyrpg.op.dto.ArquivoDoAgente.PaginaDoDiario;
import br.com.flyrpg.op.dto.PedidoDeAgente;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.op.ConferenciaDoAgente;
import br.com.flyrpg.retrato.Imagem;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.exc.UnrecognizedPropertyException;
import tools.jackson.databind.json.JsonMapper;

/** Duplicar, exportar e importar o agente, com o diário e o retrato. */
@Service
public class ArquivoDoAgenteService {

    private static final String COPIA = " (cópia)";
    private static final int PAGINAS_NO_MAXIMO = 1000;
    private static final int TITULO_NO_MAXIMO = 120;
    private static final int TEXTO_NO_MAXIMO = 20_000;

    private final AgenteService agentes;
    private final Estante estante;
    private final ArquivoService arquivos;
    private final JdbcClient banco;
    private final JsonMapper leitor;

    public ArquivoDoAgenteService(AgenteService agentes, Estante estante, ArquivoService arquivos, JdbcClient banco, JsonMapper json) {
        this.agentes = agentes;
        this.estante = estante;
        this.arquivos = arquivos;
        this.banco = banco;
        // Um campo escrito errado sumiria em silêncio
        this.leitor = json.rebuild().enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();
    }

    /** Uma cópia igual, fora de qualquer campanha, que também pode desfazer os passos de NEX. */
    @Transactional
    public AgenteDto duplicar(long id, long usuarioId, String nome) {
        PersonagemOp personagem = agentes.doDono(id, usuarioId);
        String novo = nome == null || nome.isBlank() ? nomeDaCopia(personagem.getNome()) : nome.strip();
        conferirNome(novo);
        AgenteDto copia = agentes.guardar(usuarioId, novo, personagem.getFicha(), personagem.getAnteriores());
        guardarDiarioERetrato(copia.id(), diario(id), retrato(id));
        return copia;
    }

    static String nomeDaCopia(String nome) {
        String base = nome.endsWith(COPIA) ? nome.substring(0, nome.length() - COPIA.length()) : nome;
        int cabe = PedidoDeAgente.NOME - COPIA.length();
        return (base.length() > cabe ? base.substring(0, cabe).strip() : base) + COPIA;
    }

    @Transactional(readOnly = true)
    public ArquivoDoAgente exportar(long id, long usuarioId) {
        PersonagemOp personagem = agentes.doDono(id, usuarioId);
        return new ArquivoDoAgente(new Dados(personagem.getNome(), personagem.getFicha(), diario(id), retrato(id)));
    }

    /** Ou entra o agente inteiro, ou nada. */
    @Transactional
    public AgenteImportadoDto importar(String texto, long usuarioId) {
        Dados dados = ler(arquivos.ler(texto));
        if (dados.nome() == null || dados.nome().isBlank()) {
            throw erro("O arquivo não traz o nome do agente");
        }
        conferirNome(dados.nome().strip());
        if (dados.ficha() == null) {
            throw erro("O arquivo não traz a ficha do agente");
        }
        if (dados.diario().size() > PAGINAS_NO_MAXIMO || dados.diario().stream().anyMatch(p -> p.titulo() == null
                || p.titulo().isBlank() || p.titulo().length() > TITULO_NO_MAXIMO
                || p.texto() != null && p.texto().length() > TEXTO_NO_MAXIMO)) {
            throw erro("Uma das páginas do diário não tem título ou é grande demais");
        }
        ConferenciaDoAgente.Conferido conferido = ConferenciaDoAgente.conferir(dados.ficha(), estante.para(usuarioId));
        AgenteDto agente = agentes.guardar(usuarioId, dados.nome().strip(), conferido.agente(), List.of());
        guardarDiarioERetrato(agente.id(), dados.diario(), dados.retrato());
        return new AgenteImportadoDto(agente, conferido.avisos());
    }

    private Dados ler(JsonNode raiz) {
        if (!raiz.path("agente").isObject()) {
            throw erro(raiz.has("personagem") ? "Este arquivo é de um personagem de outro sistema"
                    : "Não achei o agente no arquivo. Use um arquivo exportado pela ficha");
        }
        if (raiz.path("versao").asInt(0) > ArquivoDoAgente.VERSAO) {
            throw erro("O arquivo é de uma versão mais nova do FlyRPG");
        }
        if (temNuloEmLista(raiz.get("agente"))) {
            throw erro("Uma das listas do agente tem um valor vazio (null)");
        }
        try {
            return leitor.treeToValue(raiz.get("agente"), Dados.class);
        } catch (UnrecognizedPropertyException e) {
            throw erro("O campo \"" + e.getPropertyName() + "\" não existe");
        } catch (JacksonException e) {
            throw erro(ConversorDeDados.motivo(e));
        }
    }

    private static boolean temNuloEmLista(JsonNode no) {
        for (JsonNode dentro : no) {
            if (no.isArray() && dentro.isNull() || temNuloEmLista(dentro)) {
                return true;
            }
        }
        return false;
    }

    private List<PaginaDoDiario> diario(long id) {
        return banco.sql("select titulo, texto, criado_em, atualizado_em from anotacao where personagem_id = ? order by criado_em, id")
                .param(id).query((l, n) -> new PaginaDoDiario(l.getString(1), l.getString(2), l.getTimestamp(3).toInstant(),
                        l.getTimestamp(4).toInstant())).list();
    }

    private byte[] retrato(long id) {
        return banco.sql("select imagem from retrato where personagem_id = ?").param(id)
                .query((l, n) -> l.getBytes(1)).optional().orElse(null);
    }

    private void guardarDiarioERetrato(long id, List<PaginaDoDiario> diario, byte[] retrato) {
        for (PaginaDoDiario p : diario) {
            banco.sql("insert into anotacao (personagem_id, titulo, texto, criado_em, atualizado_em) values (?, ?, ?, ?, ?)")
                    .params(id, p.titulo().strip(), p.texto() == null ? "" : p.texto(), data(p.criadaEm()), data(p.mudadaEm())).update();
        }
        if (retrato != null) {
            Imagem imagem = Imagem.de(retrato);
            banco.sql("insert into retrato (personagem_id, tipo, imagem, atualizado_em) values (?, ?, ?, ?)")
                    .params(id, imagem.tipo(), imagem.bytes(), data(null)).update();
        }
    }

    private static Timestamp data(Instant quando) {
        return Timestamp.from(quando == null ? Instant.now() : quando);
    }

    private static void conferirNome(String nome) {
        if (nome.length() > PedidoDeAgente.NOME) {
            throw erro("O nome vai de 1 a " + PedidoDeAgente.NOME + " letras");
        }
    }

    private static RegraVioladaException erro(String motivo) {
        return new RegraVioladaException(List.of(motivo));
    }
}
