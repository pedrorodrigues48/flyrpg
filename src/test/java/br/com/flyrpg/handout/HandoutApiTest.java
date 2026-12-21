package br.com.flyrpg.handout;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Handouts: o mestre prepara e revela; o jogador só vê o que foi revelado. */
class HandoutApiTest extends ApiTest {

    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0};

    private String mestre;
    private String pedro;
    private String intruso;
    private String url;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        intruso = novoJogador("Intruso");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina Perdida\" }");
        long campanha = ((Integer) ler(criada, "$.id")).longValue();
        postar("/api/convites/" + ler(criada, "$.codigoDeConvite"), pedro, "{}").andExpect(status().isOk());
        url = "/api/campanhas/" + campanha + "/handouts";
    }

    private long novoHandout(String titulo) throws Exception {
        return ((Integer) ler(postar(url, mestre, "{ \"titulo\": \"" + titulo + "\", \"texto\": \"Segredo\" }"),
                "$.id")).longValue();
    }

    private ResultActions enviarImagem(String token, long id, byte[] arquivo) throws Exception {
        return api.perform(put(url + "/" + id + "/imagem").header("Authorization", "Bearer " + token)
                .contentType("application/octet-stream").content(arquivo));
    }

    @Test
    void handoutNovoFicaEscondidoDoJogador() throws Exception {
        novoHandout("Carta do ferreiro");

        buscar(url, mestre).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].revelado").value(false));
        buscar(url, pedro).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void revelarMostraAoJogadorEEsconderTiraDeNovo() throws Exception {
        long id = novoHandout("Carta do ferreiro");

        postar(url + "/" + id + "/revelar", mestre, "{}").andExpect(status().isOk())
                .andExpect(jsonPath("$.revelado").value(true))
                .andExpect(jsonPath("$.reveladoEm").exists());
        buscar(url, pedro).andExpect(jsonPath("$[0].titulo").value("Carta do ferreiro"))
                .andExpect(jsonPath("$[0].texto").value("Segredo"));

        postar(url + "/" + id + "/esconder", mestre, "{}").andExpect(jsonPath("$.revelado").value(false));
        buscar(url, pedro).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void soOMestrePreparaRevelaEdita() throws Exception {
        long id = novoHandout("Carta");

        postar(url, pedro, "{ \"titulo\": \"Meu\" }").andExpect(status().isForbidden());
        postar(url + "/" + id + "/revelar", pedro, "{}").andExpect(status().isForbidden());
        trocar(url + "/" + id, pedro, "{ \"titulo\": \"Trocado\" }").andExpect(status().isForbidden());
        apagar(url + "/" + id, pedro).andExpect(status().isForbidden());
        enviarImagem(pedro, id, PNG).andExpect(status().isForbidden());
    }

    @Test
    void quemNaoEDaMesaNaoVeNada() throws Exception {
        long id = novoHandout("Carta");
        postar(url + "/" + id + "/revelar", mestre, "{}");

        buscar(url, intruso).andExpect(status().isForbidden());
        buscar(url + "/" + id + "/imagem", intruso).andExpect(status().isForbidden());
    }

    @Test
    void aImagemSoChegaAoJogadorDepoisDeRevelada() throws Exception {
        long id = novoHandout("Mapa do tesouro");
        enviarImagem(mestre, id, PNG).andExpect(status().isNoContent());

        buscar(url, mestre).andExpect(jsonPath("$[0].temImagem").value(true));
        buscar(url + "/" + id + "/imagem", mestre).andExpect(content().contentType("image/png"))
                .andExpect(content().bytes(PNG));
        buscar(url + "/" + id + "/imagem", pedro).andExpect(status().isNotFound());

        postar(url + "/" + id + "/revelar", mestre, "{}");
        buscar(url + "/" + id + "/imagem", pedro).andExpect(status().isOk())
                .andExpect(content().bytes(PNG));
        buscar(url, pedro).andExpect(jsonPath("$[0].temImagem").value(true));
    }

    @Test
    void arquivoQueNaoEImagemDevolve422EHandoutSemImagemDevolve204() throws Exception {
        long id = novoHandout("Carta");
        enviarImagem(mestre, id, "não sou imagem".getBytes()).andExpect(status().isUnprocessableContent());
        buscar(url + "/" + id + "/imagem", mestre).andExpect(status().isNoContent());
    }

    @Test
    void tirarAImagemEApagarOHandout() throws Exception {
        long id = novoHandout("Carta");
        enviarImagem(mestre, id, PNG);
        apagar(url + "/" + id + "/imagem", mestre).andExpect(status().isNoContent());
        buscar(url, mestre).andExpect(jsonPath("$[0].temImagem").value(false));

        apagar(url + "/" + id, mestre).andExpect(status().isNoContent());
        buscar(url, mestre).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void handoutDeOutraCampanhaNaoSeAcha() throws Exception {
        long id = novoHandout("Carta");
        var outra = postar("/api/campanhas", mestre, "{ \"nome\": \"Outra\" }");
        String urlOutra = "/api/campanhas/" + ler(outra, "$.id") + "/handouts";

        postar(urlOutra + "/" + id + "/revelar", mestre, "{}").andExpect(status().isNotFound());
    }
}
