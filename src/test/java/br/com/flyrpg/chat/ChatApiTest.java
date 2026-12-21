package br.com.flyrpg.chat;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** O chat da mesa. */
class ChatApiTest extends ApiTest {

    private String ana;
    private String pedro;
    private String intruso;
    private String url;

    @BeforeEach
    void montarAMesa() throws Exception {
        ana = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        intruso = novoJogador("Intruso");
        var criada = postar("/api/campanhas", ana, "{ \"nome\": \"A Mina Perdida\" }");
        long campanha = ((Integer) ler(criada, "$.id")).longValue();
        postar("/api/convites/" + ler(criada, "$.codigoDeConvite"), pedro, "{}").andExpect(status().isOk());
        url = "/api/campanhas/" + campanha + "/chat";
    }

    @Test
    void todosDaMesaLeemEEscrevemEVeemDeQuemEACada() throws Exception {
        postar(url, ana, "{ \"texto\": \"Bem-vindos!\" }").andExpect(status().isCreated())
                .andExpect(jsonPath("$.quem").value("Ana"))
                .andExpect(jsonPath("$.souEu").value(true));
        postar(url, pedro, "{ \"texto\": \"  Cheguei  \" }").andExpect(status().isCreated());

        buscar(url, pedro)
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].texto").value("Bem-vindos!"))
                .andExpect(jsonPath("$[0].souEu").value(false))
                .andExpect(jsonPath("$[1].texto").value("Cheguei"))
                .andExpect(jsonPath("$[1].quem").value("Pedro"))
                .andExpect(jsonPath("$[1].souEu").value(true));
    }

    @Test
    void quemNaoEDaMesaNaoLeNemEscreve() throws Exception {
        buscar(url, intruso).andExpect(status().isForbidden());
        postar(url, intruso, "{ \"texto\": \"Oi\" }").andExpect(status().isForbidden());
    }

    @Test
    void mensagemVaziaOuGrandeDemaisERecusada() throws Exception {
        postar(url, ana, "{ \"texto\": \"   \" }").andExpect(status().isBadRequest());
        postar(url, ana, "{ \"texto\": \"" + "a".repeat(1001) + "\" }").andExpect(status().isBadRequest());
    }

    @Test
    void aTelaMostraSoAsUltimasCemMensagens() throws Exception {
        for (int i = 1; i <= ChatService.MENSAGENS_NA_TELA + 5; i++) {
            postar(url, ana, "{ \"texto\": \"m" + i + "\" }").andExpect(status().isCreated());
        }
        buscar(url, ana)
                .andExpect(jsonPath("$.length()").value(ChatService.MENSAGENS_NA_TELA))
                .andExpect(jsonPath("$[0].texto").value("m6"))
                .andExpect(jsonPath("$[99].texto").value("m105"));
    }
}
