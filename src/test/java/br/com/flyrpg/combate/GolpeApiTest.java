package br.com.flyrpg.combate;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** O mestre abre a ficha do monstro no combate, rola as ações e aplica o dano. */
class GolpeApiTest extends ApiTest {

    private String ana;
    private String pedro;
    private String campanha;
    private String combate;
    private long thorin;
    private String convite;

    @BeforeEach
    void montarAMesa() throws Exception {
        ana = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        var criada = postar("/api/campanhas", ana, "{ \"nome\": \"A Mina Perdida\" }");
        campanha = "/api/campanhas/" + ler(criada, "$.id");
        combate = campanha + "/combate";
        thorin = criarPersonagem(pedro, THORIN);
        convite = "/api/convites/" + ler(criada, "$.codigoDeConvite");
        postar(convite, pedro, "{ \"personagemId\": " + thorin + " }")
                .andExpect(status().isOk());
        postar(combate, ana, "{ \"incluirGrupo\": true }").andExpect(status().isCreated());
    }

    private long idDe(String nome) throws Exception {
        List<Integer> ids = ler(buscar(combate, ana), "$.combatentes[?(@.nome == '" + nome + "')].id");
        return ids.getFirst();
    }

    private long entra(String codigo, String nome) throws Exception {
        postar(combate + "/monstros", ana, "{ \"codigo\": \"" + codigo + "\", \"quantidade\": 1 }").andExpect(status().isOk());
        return idDe(nome);
    }

    private String rolarDe(long combatente, String habilidade) throws Exception {
        List<String> nomes = ler(buscar(combate + "/combatentes/" + combatente + "/monstro", ana), "$.habilidades[*].nome");
        return combate + "/combatentes/" + combatente + "/habilidades/" + nomes.indexOf(habilidade) + "/rolar";
    }

    private static String dano(long alvo, String danos, String resto) {
        return "{ \"alvos\": [{ \"combatenteId\": " + alvo + " }], \"danos\": [" + danos + "]" + resto + " }";
    }

    // ---------- A ficha ----------

    @Test
    void oMestreAbreAFichaDoMonstroDoCombate() throws Exception {
        long goblin = entra("goblin", "Goblin");

        buscar(combate, ana).andExpect(jsonPath("$.combatentes[?(@.id == " + goblin + ")].temFicha").value(true))
                .andExpect(jsonPath("$.combatentes[?(@.nome == 'Thorin')].temFicha").value(false));
        buscar(combate + "/combatentes/" + goblin + "/monstro", ana).andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Goblin"))
                .andExpect(jsonPath("$.habilidades[?(@.nome == 'Cimitarra')].ataque").value(4));
        buscar(combate + "/combatentes/" + idDe("Thorin") + "/monstro", ana).andExpect(status().isNotFound());
    }

    @Test
    void oJogadorNaoRecebeNadaDoMonstro() throws Exception {
        long goblin = entra("goblin", "Goblin");

        buscar(combate, pedro).andExpect(status().isOk())
                .andExpect(jsonPath("$.combatentes[*].temFicha", not(hasItem(true))))
                .andExpect(content().string(not(containsString("Cimitarra"))));
        buscar(combate + "/combatentes/" + goblin + "/monstro", pedro).andExpect(status().isForbidden());
        postar(combate + "/combatentes/" + goblin + "/habilidades/0/rolar", pedro, "{}").andExpect(status().isForbidden());
        postar(combate + "/dano", pedro, dano(goblin, "{ \"valor\": 5 }", "")).andExpect(status().isForbidden());
        buscar(combate + "/combatentes/" + goblin + "/monstro", novoJogador("Caio")).andExpect(status().isForbidden());
    }

    // ---------- Rolar ----------

    @Test
    void rolaOAtaqueEODano() throws Exception {
        String cimitarra = rolarDe(entra("goblin", "Goblin"), "Cimitarra");
        dados.proximos(12, 4); // 12 + 4 = 16 para acertar; 4 + 2 = 6 de dano

        postar(cimitarra, ana, "{}").andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Cimitarra"))
                .andExpect(jsonPath("$.ataque.total").value(16))
                .andExpect(jsonPath("$.critico").value(false))
                .andExpect(jsonPath("$.danos[0].valor").value(6))
                .andExpect(jsonPath("$.danos[0].tipo").value("CORTANTE"));
    }

    @Test
    void vinteNaturalDobraOsDadosEUmNaturalNaoCausaDano() throws Exception {
        String cimitarra = rolarDe(entra("goblin", "Goblin"), "Cimitarra");
        dados.proximos(20, 3, 5);
        postar(cimitarra, ana, "{}").andExpect(jsonPath("$.critico").value(true))
                .andExpect(jsonPath("$.danos[0].expressao").value("2d6+2"))
                .andExpect(jsonPath("$.danos[0].valor").value(10));

        dados.proximos(1);
        postar(cimitarra, ana, "{}").andExpect(jsonPath("$.errou").value(true))
                .andExpect(jsonPath("$.danos.length()").value(0));
    }

    @Test
    void aCondicaoDoMonstroEntraNaConta() throws Exception {
        long goblin = entra("goblin", "Goblin");
        String cimitarra = rolarDe(goblin, "Cimitarra");
        trocar(combate + "/combatentes/" + goblin, ana, "{ \"condicoes\": [\"ENVENENADO\"] }").andExpect(status().isOk());

        dados.proximos(15, 6, 1);
        postar(cimitarra, ana, "{}").andExpect(jsonPath("$.ataque.modo").value("DESVANTAGEM"))
                .andExpect(jsonPath("$.ataque.total").value(10));
        // A vantagem que o mestre deu anula a desvantagem
        dados.proximos(15, 1);
        postar(cimitarra, ana, "{ \"modo\": \"VANTAGEM\" }").andExpect(jsonPath("$.ataque.modo").value("NORMAL"));
    }

    @Test
    void oSoproTrazASalvaguardaEmVezDoAtaque() throws Exception {
        String sopro = rolarDe(entra("cao-infernal", "Cão Infernal"), "Sopro de Fogo");
        dados.proximos(1, 2, 3, 4, 5, 6);

        postar(sopro, ana, "{}").andExpect(status().isOk())
                .andExpect(jsonPath("$.ataque").doesNotExist())
                .andExpect(jsonPath("$.salvaguarda.atributo").value("DESTREZA"))
                .andExpect(jsonPath("$.salvaguarda.cd").value(12))
                .andExpect(jsonPath("$.salvaguarda.aoPassar").value("METADE"))
                .andExpect(jsonPath("$.danos[0].valor").value(21))
                .andExpect(jsonPath("$.danos[0].quando").value("SALVAGUARDA"));
    }

    @Test
    void aRolagemDoMonstroSoApareceParaAMesaSeOMestreQuiser() throws Exception {
        String cimitarra = rolarDe(entra("goblin", "Goblin"), "Cimitarra");
        String historico = campanha + "/rolagens";
        dados.proximos(12, 4);
        postar(cimitarra, ana, "{}").andExpect(status().isOk());

        buscar(historico, pedro).andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        buscar(historico, ana).andExpect(jsonPath("$[1].rolagem.descricao").value("Goblin: Cimitarra"));

        dados.proximos(12, 4);
        postar(cimitarra, ana, "{ \"naVistaDaMesa\": true }").andExpect(status().isOk());
        buscar(historico, pedro).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void naoRolaOQueNaoTemNemOQueNaoExiste() throws Exception {
        long goblin = entra("goblin", "Goblin");
        postar(rolarDe(goblin, "Fuga Ágil"), ana, "{}").andExpect(status().isUnprocessableEntity());
        postar(combate + "/combatentes/" + goblin + "/habilidades/99/rolar", ana, "{}").andExpect(status().isNotFound());
        postar(combate + "/combatentes/999/habilidades/0/rolar", ana, "{}").andExpect(status().isNotFound());
    }

    // ---------- Aplicar o dano ----------

    @Test
    void vulnerabilidadeEImunidadeDoEsqueleto() throws Exception {
        long esqueleto = entra("esqueleto", "Esqueleto"); // 13 PV

        postar(combate + "/dano", ana, dano(esqueleto,
                "{ \"valor\": 4, \"tipo\": \"CONCUSSAO\" }, { \"valor\": 9, \"tipo\": \"VENENO\" }", ""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.alvos[0].total").value(8))
                .andExpect(jsonPath("$.alvos[0].danos[0].defesas[0]").value("VULNERAVEL"))
                .andExpect(jsonPath("$.alvos[0].danos[1].sofrido").value(0))
                .andExpect(jsonPath("$.combate.combatentes[?(@.id == " + esqueleto + ")].pvAtual").value(5));
    }

    @Test
    void aArmaDePrataPassaPelaResistenciaDoDiabrete() throws Exception {
        long diabrete = entra("diabrete", "Diabrete"); // 10 PV

        String corte = "{ \"valor\": 5, \"tipo\": \"CORTANTE\" }";
        postar(combate + "/dano", ana, dano(diabrete, corte, "")).andExpect(jsonPath("$.alvos[0].total").value(2));
        postar(combate + "/dano", ana, dano(diabrete, corte, ", \"golpe\": [\"PRATA\"]"))
                .andExpect(jsonPath("$.alvos[0].total").value(5));
    }

    @Test
    void cadaAlvoDaExplosaoTemAPropriaSalvaguarda() throws Exception {
        long goblin = entra("goblin", "Goblin");
        long lobo = entra("lobo", "Lobo");

        postar(combate + "/dano", ana, """
                { "alvos": [{ "combatenteId": %d }, { "combatenteId": %d, "metade": true }],
                  "danos": [{ "valor": 9, "tipo": "FOGO" }] }""".formatted(goblin, lobo))
                .andExpect(jsonPath("$.alvos[0].total").value(9))
                .andExpect(jsonPath("$.alvos[1].total").value(4))
                .andExpect(jsonPath("$.combate.combatentes[?(@.id == " + goblin + ")].faixa").value("MORTO"))
                .andExpect(jsonPath("$.combate.combatentes[?(@.id == " + lobo + ")].pvAtual").value(7));
    }

    /** A mordida venenosa: a perfuração chega inteira e só o veneno cai pela metade. */
    @Test
    void aMetadePodeValerSoParaUmaParteDoDano() throws Exception {
        long lobo = entra("lobo", "Lobo");

        postar(combate + "/dano", ana, dano(lobo,
                "{ \"valor\": 3, \"tipo\": \"PERFURANTE\" }, { \"valor\": 7, \"tipo\": \"VENENO\", \"metade\": true }", ""))
                .andExpect(jsonPath("$.alvos[0].danos[0].sofrido").value(3))
                .andExpect(jsonPath("$.alvos[0].danos[1].sofrido").value(3))
                .andExpect(jsonPath("$.alvos[0].total").value(6));
    }

    @Test
    void oDanoNoPersonagemVaiParaAFichaDele() throws Exception {
        long alvo = idDe("Thorin"); // 14 PV

        postar(combate + "/dano", ana, dano(alvo, "{ \"valor\": 5, \"tipo\": \"CORTANTE\" }", ""))
                .andExpect(jsonPath("$.alvos[0].total").value(5));
        buscar("/api/personagens/" + thorin + "/estado", pedro).andExpect(jsonPath("$.pv.atual").value(9));

        // O mestre sabe que ele resiste (fúria, magia): o sistema aceita o ajuste
        postar(combate + "/dano", ana, """
                { "alvos": [{ "combatenteId": %d, "ajuste": "RESISTENTE" }], "danos": [{ "valor": 5 }] }""".formatted(alvo))
                .andExpect(jsonPath("$.alvos[0].total").value(2));
        // Cai a 0 PV: fica inconsciente
        postar(combate + "/dano", ana, dano(alvo, "{ \"valor\": 8 }", "")).andExpect(status().isOk());
        buscar(combate, ana).andExpect(jsonPath("$.combatentes[?(@.id == " + alvo + ")].faixa").value("CAIDO"));
    }

    @Test
    void oDanoDoMestreTestaAConcentracaoDoJogador() throws Exception {
        String bia = novoJogador("Bia");
        long elara = criarPersonagem(bia, ELARA);
        postar(convite, bia, "{ \"personagemId\": " + elara + " }").andExpect(status().isOk());
        apagar(combate, ana);
        postar(combate, ana, "{ \"incluirGrupo\": true }").andExpect(status().isCreated());
        banco.update("update personagem_dnd5e set concentrando_em = 'detectar-magia' where personagem_id = ?", elara);

        dados.proximos(2); // 2 + 1 de CON: não chega na CD 10
        postar(combate + "/dano", ana, dano(idDe("Elara"), "{ \"valor\": 3 }", "")).andExpect(status().isOk())
                .andExpect(jsonPath("$.alvos[0].salvaguardaDeConcentracao.total").value(3))
                .andExpect(jsonPath("$.alvos[0].concentracaoEncerrada").value("Detectar Magia"));
    }

    @Test
    void petrificadoResisteATudo() throws Exception {
        long lobo = entra("lobo", "Lobo");
        trocar(combate + "/combatentes/" + lobo, ana, "{ \"condicoes\": [\"PETRIFICADO\"] }").andExpect(status().isOk());

        postar(combate + "/dano", ana, dano(lobo, "{ \"valor\": 9, \"tipo\": \"FOGO\" }", ""))
                .andExpect(jsonPath("$.alvos[0].total").value(4));
    }

    @Test
    void recusaPedidoSemSentido() throws Exception {
        long lobo = entra("lobo", "Lobo");
        postar(combate + "/dano", ana, dano(lobo, "{ \"valor\": -1 }", "")).andExpect(status().isBadRequest());
        postar(combate + "/dano", ana, dano(lobo, "", "")).andExpect(status().isBadRequest());
        postar(combate + "/dano", ana, dano(999, "{ \"valor\": 1 }", "")).andExpect(status().isNotFound());
        postar(combate + "/dano", ana, "{ \"alvos\": [{ \"combatenteId\": " + lobo + " }, { \"combatenteId\": " + lobo
                + " }], \"danos\": [{ \"valor\": 1 }] }").andExpect(status().isUnprocessableEntity());
    }

    // ---------- Nada quebra ----------

    @Test
    void oMonstroProprioRolaEContinuaNoCombateDepoisDeApagado() throws Exception {
        var criado = postar(campanha + "/monstros", ana, """
                { "nome": "Sapo de Brasa", "tamanho": "Pequeno", "tipo": "Fera", "classeDeArmadura": 12, "pv": 9,
                  "deslocamento": 20, "forca": 8, "destreza": 14, "constituicao": 12, "inteligencia": 2,
                  "sabedoria": 10, "carisma": 5, "nd": "1/4",
                  "defesas": [{ "tipo": "IMUNE", "danos": ["FOGO"] }],
                  "habilidades": [{ "nome": "Língua Quente", "descricao": "Gruda e queima.", "ataque": 4,
                                    "danos": [{ "dados": "1d6", "tipo": "FOGO" }] }] }""").andExpect(status().isCreated());
        int id = ler(criado, "$.id");
        postar(combate + "/monstros", ana, "{ \"monstroId\": " + id + ", \"quantidade\": 1 }").andExpect(status().isOk());
        long sapo = idDe("Sapo de Brasa");

        apagar(campanha + "/monstros/" + id, ana).andExpect(status().isNoContent());

        dados.proximos(10, 3);
        postar(rolarDe(sapo, "Língua Quente"), ana, "{}").andExpect(jsonPath("$.ataque.total").value(14))
                .andExpect(jsonPath("$.danos[0].valor").value(3));
        postar(combate + "/dano", ana, dano(sapo, "{ \"valor\": 9, \"tipo\": \"FOGO\" }", ""))
                .andExpect(jsonPath("$.alvos[0].total").value(0));
    }

    /** Um combate que começou antes da V24 não sabe qual é o monstro, mas continua de pé. */
    @Test
    void oCombateAntigoContinuaSemAFicha() throws Exception {
        long goblin = entra("goblin", "Goblin");
        banco.update("update combatente set conteudo_id = null");

        buscar(combate, ana).andExpect(jsonPath("$.combatentes[*].temFicha", not(hasItem(true))));
        buscar(combate + "/combatentes/" + goblin + "/monstro", ana).andExpect(status().isNotFound());
        postar(combate + "/dano", ana, dano(goblin, "{ \"valor\": 3 }", "")).andExpect(jsonPath("$.alvos[0].total").value(3));
    }
}
