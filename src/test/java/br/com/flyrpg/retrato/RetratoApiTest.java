package br.com.flyrpg.retrato;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

class RetratoApiTest extends ApiTest {

    String pedro;
    String retrato;

    @BeforeEach
    void criarThorin() throws Exception {
        pedro = novoJogador("Pedro");
        retrato = "/api/personagens/" + criarPersonagem(pedro, THORIN) + "/retrato";
    }

    ResultActions enviarImagem(String token, String tipoDito, byte[] arquivo) throws Exception {
        return api.perform(put(retrato).header("Authorization", "Bearer " + token)
                .contentType(tipoDito).content(arquivo));
    }

    @Test
    void semRetratoDevolve204() throws Exception {
        buscar(retrato, pedro).andExpect(status().isNoContent());
    }

    @Test
    void guardaEDevolveAImagemComOTipoDeVerdade() throws Exception {
        enviarImagem(pedro, "application/octet-stream", ImagemTest.PNG).andExpect(status().isNoContent());

        buscar(retrato, pedro)
                .andExpect(status().isOk())
                .andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(ImagemTest.PNG));
    }

    @Test
    void enviarDeNovoTrocaORetrato() throws Exception {
        enviarImagem(pedro, "image/png", ImagemTest.PNG);
        enviarImagem(pedro, "image/jpeg", ImagemTest.JPEG).andExpect(status().isNoContent());

        buscar(retrato, pedro).andExpect(content().contentType("image/jpeg"));
    }

    @Test
    void arquivoQueNaoEImagemDevolve422() throws Exception {
        enviarImagem(pedro, "image/png", "não sou imagem".getBytes())
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.detail").value("Use uma imagem PNG, JPEG ou WebP"));
    }

    @Test
    void tirarORetratoVoltaPara204() throws Exception {
        enviarImagem(pedro, "image/png", ImagemTest.PNG);

        apagar(retrato, pedro).andExpect(status().isNoContent());

        buscar(retrato, pedro).andExpect(status().isNoContent());
    }

    @Test
    void outroJogadorNaoVeNemTrocaORetrato() throws Exception {
        String ana = novoJogador("Ana");

        buscar(retrato, ana).andExpect(status().isForbidden());
        enviarImagem(ana, "image/png", ImagemTest.PNG).andExpect(status().isForbidden());
    }
}
