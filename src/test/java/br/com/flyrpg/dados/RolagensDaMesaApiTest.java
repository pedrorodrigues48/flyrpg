package br.com.flyrpg.dados;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RolagensDaMesaApiTest extends ApiTest {

    private String mestre;
    private String pedro;
    private long campanha;
    private String codigo;
    private long thorin;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina Perdida\" }");
        campanha = ((Integer) ler(criada, "$.id")).longValue();
        codigo = ler(criada, "$.codigoDeConvite");
        thorin = criarPersonagem(pedro, THORIN);
        postar("/api/convites/" + codigo, pedro, "{ \"personagemId\": " + thorin + " }")
                .andExpect(status().isOk());
    }

    private String historico() {
        return "/api/campanhas/" + campanha + "/rolagens";
    }

    @Test
    void aRolagemDaFichaApareceParaAMesa() throws Exception {
        postar("/api/rolagens", pedro,
                "{ \"expressao\": \"1d20+3\", \"descricao\": \"Atletismo\", \"personagemId\": " + thorin + " }")
                .andExpect(status().isCreated());

        buscar(historico(), mestre)
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].quem").value("Pedro"))
                .andExpect(jsonPath("$[0].personagem").value("Thorin"))
                .andExpect(jsonPath("$[0].rolagem.descricao").value("Atletismo"));
    }

    @Test
    void aRolagemSoltaNaoVaiParaAMesa() throws Exception {
        postar("/api/rolagens", pedro, "{ \"expressao\": \"1d20\" }").andExpect(status().isCreated());

        buscar(historico(), mestre).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void aSecretaSoOMestreVe() throws Exception {
        postar("/api/rolagens", mestre,
                "{ \"expressao\": \"1d20\", \"campanhaId\": " + campanha + ", \"secreta\": true }")
                .andExpect(status().isCreated());

        buscar(historico(), mestre).andExpect(jsonPath("$[0].secreta").value(true));
        buscar(historico(), pedro).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void jogadorNaoRolaEmSegredo() throws Exception {
        postar("/api/rolagens", pedro,
                "{ \"expressao\": \"1d20\", \"campanhaId\": " + campanha + ", \"secreta\": true }")
                .andExpect(status().isForbidden());
        postar("/api/rolagens", pedro, "{ \"expressao\": \"1d20\", \"secreta\": true }")
                .andExpect(status().isForbidden());
    }

    @Test
    void quemEstaForaNaoRolaNemLe() throws Exception {
        String caio = novoJogador("Caio");

        postar("/api/rolagens", caio, "{ \"expressao\": \"1d20\", \"campanhaId\": " + campanha + " }")
                .andExpect(status().isForbidden());
        postar("/api/rolagens", caio, "{ \"expressao\": \"1d20\", \"personagemId\": " + thorin + " }")
                .andExpect(status().isForbidden());
        buscar(historico(), caio).andExpect(status().isForbidden());
    }
}
