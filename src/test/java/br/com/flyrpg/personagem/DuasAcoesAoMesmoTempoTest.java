package br.com.flyrpg.personagem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/**
 * Duas ações no mesmo personagem, cada uma numa transação de verdade. A segunda começa quando a
 * primeira já mexeu no personagem mas ainda não gravou: o pior momento possível, sempre igual.
 */
class DuasAcoesAoMesmoTempoTest extends ApiTest {

    @Autowired
    private PlatformTransactionManager transacoes;

    private String mestre;
    private String pedro;
    private String bia;
    private String campanha;
    private String loja;
    private long thorin;
    private long elara;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        bia = novoJogador("Bia");
        thorin = criarPersonagem(pedro, THORIN);
        elara = criarPersonagem(bia, ELARA);
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina\" }");
        campanha = "/api/campanhas/" + ler(criada, "$.id");
        String convite = "/api/convites/" + ler(criada, "$.codigoDeConvite");
        certo(postar(convite, bia, "{ \"personagemId\": " + elara + " }"));
        certo(postar(convite, pedro, "{ \"personagemId\": " + thorin + " }"));
        loja = campanha + "/lojas/" + ler(postar(campanha + "/lojas", mestre, "{ \"nome\": \"Osk\", \"compraPor\": 50 }"), "$.lojas[0].id");
        certo(trocar(loja, mestre, "{ \"nome\": \"Osk\", \"compraPor\": 50, \"aberta\": true }"));
        certo(trocar(loja + "/itens", mestre, "{ \"codigo\": \"tocha\", \"preco\": { \"quantidade\": 10, \"moeda\": \"PO\" } }"));
        certo(trocar(ficha(thorin) + "/inventario/moedas", pedro, "{ \"po\": 50 }"));
    }

    @Test
    void oMestreDaDanoEnquantoOJogadorCompra() throws Exception {
        certo(postar(campanha + "/combate", mestre, "{ \"incluirGrupo\": true }"));
        long alvo = banco.queryForObject("select id from combatente where personagem_id = ?", Long.class, thorin);
        aoMesmoTempo(() -> comprar(1), () -> certo(postar(campanha + "/combate/dano", mestre,
                "{ \"danos\": [{ \"valor\": 5, \"tipo\": \"FOGO\" }], \"alvos\": [{ \"combatenteId\": " + alvo + " }] }")));
        confere(thorin, "pv_atual", 9);
        confere(thorin, "po", 40);
        assertThat(quantos(thorin, "tocha")).isEqualTo(1);
    }

    @Test
    void oJogadorCompraEnquantoOMestreDaDano() throws Exception {
        aoMesmoTempo(() -> certo(postar(ficha(thorin) + "/estado/dano", pedro, "{ \"valor\": 5 }")), () -> comprar(1));
        confere(thorin, "pv_atual", 9);
        confere(thorin, "po", 40);
        assertThat(quantos(thorin, "tocha")).isEqualTo(1);
    }

    @Test
    void doisCliquesEmComprarPagamELevamDuas() throws Exception {
        aoMesmoTempo(() -> comprar(1), () -> comprar(1));
        confere(thorin, "po", 30);
        assertThat(quantos(thorin, "tocha")).isEqualTo(2);
    }

    @Test
    void doisCliquesSemDinheiroParaOsDoisSoCompramUma() throws Exception {
        aoMesmoTempo(() -> comprar(4), () -> postar(loja + "/compras", pedro, "{ \"codigo\": \"tocha\", \"quantidade\": 4 }")
                .andExpect(status().isUnprocessableContent()));
        confere(thorin, "po", 10);
        assertThat(quantos(thorin, "tocha")).isEqualTo(4);
    }

    @Test
    void oBauEAFichaJuntos() throws Exception {
        certo(postar(campanha + "/bau/colocar", mestre, "{ \"descricao\": \"Achado\", \"po\": 100 }"));
        aoMesmoTempo(() -> certo(postar(ficha(thorin) + "/inventario/itens", pedro, "{ \"codigo\": \"tocha\" }")),
                () -> certo(postar(campanha + "/bau/pegar", pedro, "{ \"po\": 100 }")));
        confere(thorin, "po", 150);
        assertThat(quantos(thorin, "tocha")).isEqualTo(1);
    }

    @Test
    void doisDanosSomam() throws Exception {
        aoMesmoTempo(() -> certo(postar(ficha(thorin) + "/estado/dano", pedro, "{ \"valor\": 5 }")),
                () -> certo(postar(ficha(thorin) + "/estado/dano", pedro, "{ \"valor\": 4 }")));
        confere(thorin, "pv_atual", 5);
    }

    @Test
    void tesouroEXpDoMestreNaoApagamOQueOJogadorFez() throws Exception {
        certo(trocar(ficha(thorin) + "/avanco", pedro, "{ \"avanco\": \"XP\" }"));
        long membro = banco.queryForObject("select id from membro_campanha where personagem_id = ?", Long.class, thorin);
        aoMesmoTempo(() -> certo(postar(ficha(thorin) + "/estado/dano", pedro, "{ \"valor\": 5 }")),
                () -> certo(postar(campanha + "/tesouros/recompensas", mestre,
                        "{ \"descricao\": \"Vitória\", \"xp\": 100, \"inspiracao\": true, \"membros\": [" + membro + "] }")));
        confere(thorin, "pv_atual", 9);
        confere(thorin, "xp", 100);
    }

    /** Cada um pede os mesmos dois personagens numa ordem: se um segurasse por vez, um esperaria o outro para sempre. */
    @Test
    void duasEntregasEmOrdemTrocadaNaoTravam() throws Exception {
        List<Long> membros = banco.queryForList("select id from membro_campanha where personagem_id is not null order by id", Long.class);
        for (int i = 0; i < 20; i++) {
            CompletableFuture.allOf(entregarEm(membros.get(0), membros.get(1)), entregarEm(membros.get(1), membros.get(0)))
                    .orTimeout(20, TimeUnit.SECONDS).join();
        }
        confere(thorin, "po", 90);
        confere(elara, "po", 40);
    }

    /** O combate, a loja, o baú e a ficha mudando os mesmos personagens sem parar: ninguém trava e nada se perde. */
    @Test
    void aMesaInteiraMexendoJunta() throws Exception {
        certo(postar(campanha + "/combate", mestre, "{ \"incluirGrupo\": true }"));
        certo(trocar(ficha(thorin) + "/inventario/moedas", pedro, "{ \"po\": 1000 }"));
        certo(postar(campanha + "/bau/colocar", mestre, "{ \"descricao\": \"Achado\", \"po\": 400 }"));
        List<Long> alvos = banco.queryForList("select id from combatente where personagem_id is not null order by id desc", Long.class);
        List<Acao> acoes = List.of(
                () -> comprar(1),
                () -> certo(postar(campanha + "/bau/pegar", pedro, "{ \"po\": 3 }")),
                () -> certo(postar(ficha(thorin) + "/estado/pv-temporarios", pedro, "{ \"valor\": 1 }")),
                () -> certo(postar(ficha(elara) + "/xp", bia, "{ \"quantidade\": 7 }")),
                () -> certo(postar(campanha + "/combate/dano", mestre, "{ \"danos\": [{ \"valor\": 1, \"tipo\": \"FOGO\" }], \"alvos\": [{ \"combatenteId\": "
                        + alvos.get(0) + " }, { \"combatenteId\": " + alvos.get(1) + " }] }")),
                () -> certo(postar(campanha + "/combate/proximo-turno", mestre, null)));
        certo(trocar(ficha(elara) + "/avanco", bia, "{ \"avanco\": \"XP\" }"));
        CompletableFuture.allOf(acoes.stream().map(acao -> CompletableFuture.runAsync(() -> {
            for (int i = 0; i < 15; i++) {
                rodar(acao);
            }
        })).toArray(CompletableFuture[]::new)).orTimeout(60, TimeUnit.SECONDS).join();
        confere(thorin, "po", 1000 - 15 * 10 + 15 * 3);
        assertThat(quantos(thorin, "tocha")).isEqualTo(15);
        confere(elara, "xp", 15 * 7);
        confere(elara, "pv_atual", 0);
    }

    @Test
    void doisCliquesEmCriarContaFazemUmaSo() {
        String conta = "{ \"email\": \"nova@flyrpg.dev\", \"senha\": \"dado-de-vinte\", \"nome\": \"Nova\" }";
        aoMesmoTempo(() -> certo(postar("/api/contas", null, conta)),
                () -> postar("/api/contas", null, conta).andExpect(status().isConflict()));
        assertThat(banco.queryForObject("select count(*) from usuario where email = 'nova@flyrpg.dev'", Integer.class))
                .isEqualTo(1);
    }

    @Test
    void doisCliquesEmComecarCombateComecamUmSo() {
        aoMesmoTempo(() -> certo(postar(campanha + "/combate", mestre, "{ \"incluirGrupo\": true }")),
                () -> postar(campanha + "/combate", mestre, "{ \"incluirGrupo\": true }").andExpect(status().isConflict()));
        assertThat(banco.queryForObject("select count(*) from combate", Integer.class)).isEqualTo(1);
    }

    private CompletableFuture<Void> entregarEm(long primeiro, long segundo) {
        return CompletableFuture.runAsync(() -> rodar(() -> certo(postar(campanha + "/tesouros", mestre, """
                { "descricao": "Moedas", "entregas": [{ "membroId": %d, "po": 1 }, { "membroId": %d, "po": 1 }] }
                """.formatted(primeiro, segundo)))));
    }

    private ResultActions comprar(int quantidade) throws Exception {
        return certo(postar(loja + "/compras", pedro, "{ \"codigo\": \"tocha\", \"quantidade\": " + quantidade + " }"));
    }

    private static String ficha(long personagem) {
        return "/api/personagens/" + personagem;
    }

    private static ResultActions certo(ResultActions resposta) throws Exception {
        int codigo = resposta.andReturn().getResponse().getStatus();
        assertThat(codigo).as(resposta.andReturn().getRequest().getRequestURI() + ": "
                + resposta.andReturn().getResponse().getContentAsString()).isBetween(200, 299);
        return resposta;
    }

    private void confere(long personagem, String coluna, int valor) {
        assertThat(banco.queryForObject("select " + coluna + " from personagem_dnd5e where personagem_id = ?", Integer.class, personagem))
                .as(coluna).isEqualTo(valor);
    }

    private int quantos(long personagem, String item) {
        List<Integer> linhas = banco.queryForList("select quantidade from item_inventario where personagem_id = ? and codigo = ?",
                Integer.class, personagem, item);
        return linhas.stream().mapToInt(Integer::intValue).sum();
    }

    private interface Acao {
        Object fazer() throws Exception;
    }

    /** A primeira fica aberta até a segunda terminar ou parar esperando por ela no banco. */
    private void aoMesmoTempo(Acao primeira, Acao segunda) {
        CompletableFuture<?> outra = new TransactionTemplate(transacoes).execute(t -> {
            rodar(primeira);
            CompletableFuture<Void> correndo = CompletableFuture.runAsync(() -> rodar(segunda));
            long limite = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
            while (!correndo.isDone() && !alguemEsperando()) {
                assertThat(System.nanoTime()).as("a segunda nem terminou nem ficou esperando").isLessThan(limite);
                Thread.onSpinWait();
            }
            return correndo;
        });
        outra.orTimeout(20, TimeUnit.SECONDS).join();
    }

    private boolean alguemEsperando() {
        return banco.queryForObject("select count(*) from pg_locks where not granted", Integer.class) > 0;
    }

    private static void rodar(Acao acao) {
        try {
            acao.fazer();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
