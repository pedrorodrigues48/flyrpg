package br.com.flyrpg.mapa;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** O mapa simples: o mestre mexe em tudo, cada jogador só no próprio personagem. */
class MapaApiTest extends ApiTest {

    private String mestre;
    private String pedro;
    private String lia;
    private String intruso;
    private long thorin;
    private long personagemDaLia;
    private String url;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        lia = novoJogador("Lia");
        intruso = novoJogador("Intruso");
        thorin = criarPersonagem(pedro, THORIN);
        personagemDaLia = criarPersonagem(lia, THORIN.replace("Thorin", "Elara"));
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina Perdida\" }");
        long campanha = ((Integer) ler(criada, "$.id")).longValue();
        String convite = "/api/convites/" + ler(criada, "$.codigoDeConvite");
        postar(convite, pedro, "{ \"personagemId\": " + thorin + " }").andExpect(status().isOk());
        postar(convite, lia, "{ \"personagemId\": " + personagemDaLia + " }").andExpect(status().isOk());
        url = "/api/campanhas/" + campanha + "/mapa";
    }

    private long fichaDe(String token, String corpo) throws Exception {
        var resposta = postar(url + "/fichas", token, corpo).andExpect(status().isCreated());
        return ((Number) ((java.util.List<?>) ler(resposta, "$.fichas[-1:].id")).get(0)).longValue();
    }

    @Test
    void mapaVazioMostraAGradeEQuemAindaNaoFoiPostoParaOMestre() throws Exception {
        buscar(url, mestre)
                .andExpect(jsonPath("$.largura").value(20))
                .andExpect(jsonPath("$.altura").value(15))
                .andExpect(jsonPath("$.fichas.length()").value(0))
                .andExpect(jsonPath("$.foraDoMapa.length()").value(2));
        // O jogador só vê o próprio personagem como disponível
        buscar(url, pedro).andExpect(jsonPath("$.foraDoMapa.length()").value(1))
                .andExpect(jsonPath("$.foraDoMapa[0].personagemId").value(thorin))
                .andExpect(jsonPath("$.foraDoMapa[0].meu").value(true));
    }

    @Test
    void ojogadorPoeOProprioPersonagemNaPrimeiraCasaLivre() throws Exception {
        postar(url + "/fichas", pedro, "{ \"personagemId\": " + thorin + " }").andExpect(status().isCreated())
                .andExpect(jsonPath("$.fichas[0].nome").value("Thorin"))
                .andExpect(jsonPath("$.fichas[0].tipo").value("PERSONAGEM"))
                .andExpect(jsonPath("$.fichas[0].x").value(0))
                .andExpect(jsonPath("$.fichas[0].y").value(0))
                .andExpect(jsonPath("$.fichas[0].podeMover").value(true))
                .andExpect(jsonPath("$.foraDoMapa.length()").value(0));

        buscar(url, lia).andExpect(jsonPath("$.fichas[0].podeMover").value(false))
                .andExpect(jsonPath("$.fichas[0].dono").value("Pedro"));
    }

    @Test
    void ojogadorNaoPoeOPersonagemDeOutroNemMarca() throws Exception {
        postar(url + "/fichas", pedro, "{ \"personagemId\": " + personagemDaLia + " }").andExpect(status().isForbidden());
        postar(url + "/fichas", pedro, "{ \"nome\": \"Goblin\" }").andExpect(status().isForbidden());
    }

    @Test
    void oMestrePoeMarcasEPersonagensDeQualquerUm() throws Exception {
        postar(url + "/fichas", mestre, "{ \"nome\": \"Goblin 1\", \"x\": 5, \"y\": 3 }").andExpect(status().isCreated())
                .andExpect(jsonPath("$.fichas[0].tipo").value("MARCA"))
                .andExpect(jsonPath("$.fichas[0].nome").value("Goblin 1"))
                .andExpect(jsonPath("$.fichas[0].x").value(5));
        postar(url + "/fichas", mestre, "{ \"personagemId\": " + personagemDaLia + " }").andExpect(status().isCreated());
        postar(url + "/fichas", mestre, "{ \"x\": 1, \"y\": 1 }").andExpect(status().isBadRequest());
    }

    @Test
    void personagemSoApareceUmaVez() throws Exception {
        fichaDe(pedro, "{ \"personagemId\": " + thorin + " }");
        postar(url + "/fichas", pedro, "{ \"personagemId\": " + thorin + " }").andExpect(status().isBadRequest());
    }

    @Test
    void moverRespeitaDonoGradeECasaOcupada() throws Exception {
        long dele = fichaDe(pedro, "{ \"personagemId\": " + thorin + " }");
        long goblin = fichaDe(mestre, "{ \"nome\": \"Goblin\", \"x\": 4, \"y\": 4 }");

        trocar(url + "/fichas/" + dele, pedro, "{ \"x\": 2, \"y\": 3 }").andExpect(status().isOk())
                .andExpect(jsonPath("$.fichas[0].x").value(2));
        trocar(url + "/fichas/" + dele, pedro, "{ \"x\": 4, \"y\": 4 }").andExpect(status().isConflict());
        trocar(url + "/fichas/" + dele, pedro, "{ \"x\": 20, \"y\": 0 }").andExpect(status().isBadRequest());
        trocar(url + "/fichas/" + dele, pedro, "{ \"x\": 2 }").andExpect(status().isBadRequest());
        trocar(url + "/fichas/" + goblin, pedro, "{ \"x\": 9, \"y\": 9 }").andExpect(status().isForbidden());
        trocar(url + "/fichas/" + dele, lia, "{ \"x\": 9, \"y\": 9 }").andExpect(status().isForbidden());

        trocar(url + "/fichas/" + goblin, mestre, "{ \"x\": 9, \"y\": 9 }").andExpect(status().isOk());
        trocar(url + "/fichas/" + dele, mestre, "{ \"x\": 0, \"y\": 0 }").andExpect(status().isOk());
    }

    @Test
    void tirarDoMapaDevolveOPersonagemParaForaDoMapa() throws Exception {
        long dele = fichaDe(pedro, "{ \"personagemId\": " + thorin + " }");
        long goblin = fichaDe(mestre, "{ \"nome\": \"Goblin\" }");

        apagar(url + "/fichas/" + goblin, pedro).andExpect(status().isForbidden());
        apagar(url + "/fichas/" + dele, pedro).andExpect(status().isOk())
                .andExpect(jsonPath("$.fichas.length()").value(1))
                .andExpect(jsonPath("$.foraDoMapa[0].personagemId").value(thorin));
        apagar(url + "/fichas/" + goblin, mestre).andExpect(status().isOk())
                .andExpect(jsonPath("$.fichas.length()").value(0));
    }

    @Test
    void quemNaoEDaMesaNaoVeNemMexe() throws Exception {
        buscar(url, intruso).andExpect(status().isForbidden());
        postar(url + "/fichas", intruso, "{ \"nome\": \"X\" }").andExpect(status().isForbidden());
    }
}
