package br.com.flyrpg.mapa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** O mapa com imagem, monstros e névoa: o que está escondido não sai da API para o jogador. */
class NevoaApiTest extends ApiTest {

    private String mestre;
    private String pedro;
    private String campanha;
    private String mapa;
    private long thorin;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"Mina\" }");
        campanha = "/api/campanhas/" + ler(criada, "$.id");
        mapa = campanha + "/mapa";
        thorin = criarPersonagem(pedro, THORIN);
        postar("/api/convites/" + ler(criada, "$.codigoDeConvite"), pedro, "{ \"personagemId\": " + thorin + " }").andExpect(status().isOk());
    }

    private ResultActions enviarImagem(String token, byte[] arquivo) throws Exception {
        return api.perform(put(mapa + "/imagem").header("Authorization", "Bearer " + token).content(arquivo));
    }

    private ResultActions nevoa(String corpo) throws Exception {
        return trocar(mapa + "/nevoa", mestre, corpo).andExpect(status().isOk());
    }

    private byte[] imagemDe(String token) throws Exception {
        return buscar(mapa + "/imagem", token).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
    }

    @Test
    void oJogadorRecebeAImagemSoDoQueFoiRevelado() throws Exception {
        byte[] original = ImagemDoMapaTest.branca(400, 200, "png");
        buscar(mapa + "/imagem", pedro).andExpect(status().isNoContent());
        enviarImagem(mestre, original).andExpect(status().isOk()).andExpect(jsonPath("$.largura").value(20))
                .andExpect(jsonPath("$.altura").value(10)).andExpect(jsonPath("$.nevoa").value(true)); // já entra escondido

        assertThat(imagemDe(mestre)).isEqualTo(original);
        assertThat(ImagemDoMapaTest.brilho(ImagemDoMapaTest.abrir(imagemDe(pedro)), 5, 5)).isZero();

        nevoa("{ \"revelar\": true, \"area\": { \"x1\": 0, \"y1\": 0, \"x2\": 4, \"y2\": 4 } }");
        var doPedro = ImagemDoMapaTest.abrir(imagemDe(pedro));
        assertThat(ImagemDoMapaTest.brilho(doPedro, 50, 50)).isGreaterThan(250);
        assertThat(ImagemDoMapaTest.brilho(doPedro, 300, 150)).isZero();

        trocar(mapa + "/grade", mestre, "{ \"largura\": 10 }").andExpect(jsonPath("$.altura").value(5))
                .andExpect(jsonPath("$.reveladas", not(containsString("1"))));
        nevoa("{ \"ligada\": false }").andExpect(jsonPath("$.reveladas").value(nullValue()));
        assertThat(imagemDe(pedro)).isEqualTo(original);
        apagar(mapa + "/imagem", mestre).andExpect(jsonPath("$.imagem").value(nullValue()));
    }

    @Test
    void oMonstroNaNevoaNaoVaiParaOJogador() throws Exception {
        postar(campanha + "/combate", mestre, "{ \"incluirGrupo\": true }");
        postar(campanha + "/combate/monstros", mestre, "{ \"codigo\": \"ogro\", \"quantidade\": 1 }").andExpect(status().isOk());
        int ogro = ((List<Integer>) ler(buscar(mapa, mestre), "$.monstrosFora[*].combatenteId")).getFirst();
        buscar(mapa, pedro).andExpect(jsonPath("$.monstrosFora", hasSize(0)));

        postar(mapa + "/fichas", mestre, "{ \"combatenteId\": " + ogro + ", \"x\": 10, \"y\": 10 }").andExpect(status().isCreated())
                .andExpect(jsonPath("$.fichas[0].nome").value("Ogro")).andExpect(jsonPath("$.fichas[0].tipo").value("MONSTRO"))
                .andExpect(jsonPath("$.fichas[0].tamanho").value(2)).andExpect(jsonPath("$.fichas[0].faixa").value("CHEIO"));
        buscar(mapa, pedro).andExpect(jsonPath("$.fichas", hasSize(1)));

        nevoa("{ \"ligada\": true }").andExpect(jsonPath("$.fichas[0].escondida").value(true));
        long ficha = ((Integer) ler(buscar(mapa, mestre), "$.fichas[0].id")).longValue();
        buscar(mapa, pedro).andExpect(jsonPath("$.fichas", hasSize(0))).andExpect(content().string(not(containsString("Ogro"))));
        trocar(mapa + "/fichas/" + ficha, pedro, "{ \"x\": 0, \"y\": 0 }").andExpect(status().isNotFound());

        nevoa("{ \"revelar\": true, \"area\": { \"x1\": 11, \"y1\": 11, \"x2\": 11, \"y2\": 11 } }"); // uma casa dele
        buscar(mapa, pedro).andExpect(jsonPath("$.fichas[0].nome").value("Ogro"));
    }

    @Test
    void aCasaEscondidaNaoContaQuemEstaLa() throws Exception {
        postar(mapa + "/fichas", mestre, "{ \"nome\": \"Baú\", \"x\": 8, \"y\": 8 }");
        nevoa("{ \"ligada\": true }");
        postar(mapa + "/fichas", pedro, "{ \"personagemId\": " + thorin + " }").andExpect(status().isUnprocessableContent()); // nada revelado
        nevoa("{ \"revelar\": true, \"area\": { \"x1\": 3, \"y1\": 3, \"x2\": 5, \"y2\": 5 } }");
        long dele = ((Integer) ler(postar(mapa + "/fichas", pedro, "{ \"personagemId\": " + thorin + " }")
                .andExpect(jsonPath("$.fichas[0].x").value(3)).andExpect(jsonPath("$.fichas[0].y").value(3)), "$.fichas[0].id")).longValue();

        // A casa com o baú e a casa vazia respondem igual
        String aviso = "O mestre ainda não revelou essa parte do mapa";
        trocar(mapa + "/fichas/" + dele, pedro, "{ \"x\": 8, \"y\": 8 }").andExpect(jsonPath("$.erros[0]").value(aviso));
        trocar(mapa + "/fichas/" + dele, pedro, "{ \"x\": 9, \"y\": 9 }").andExpect(jsonPath("$.erros[0]").value(aviso));
        trocar(mapa + "/fichas/" + dele, pedro, "{ \"x\": 5, \"y\": 5 }").andExpect(status().isOk());
    }

    @Test
    void oMonstroGrandeOcupaQuatroCasasESaiComOCombate() throws Exception {
        postar(campanha + "/combate", mestre, "{}");
        postar(campanha + "/combate/monstros", mestre, "{ \"codigo\": \"ogro\", \"quantidade\": 2 }");
        List<Integer> ogros = ler(buscar(mapa, mestre), "$.monstrosFora[*].combatenteId");
        postar(mapa + "/fichas", mestre, "{ \"combatenteId\": " + ogros.get(0) + " }");
        postar(mapa + "/fichas", mestre, "{ \"combatenteId\": " + ogros.get(0) + " }").andExpect(status().isBadRequest());
        postar(mapa + "/fichas", mestre, "{ \"nome\": \"Barril\", \"x\": 1, \"y\": 1 }").andExpect(status().isConflict());
        postar(mapa + "/fichas", mestre, "{ \"combatenteId\": " + ogros.get(1) + " }").andExpect(jsonPath("$.fichas[1].x").value(2));

        // Tirou do combate: some do mapa. Desfez: volta para o mesmo lugar
        apagar(campanha + "/combate/combatentes/" + ogros.get(1), mestre).andExpect(status().isOk());
        buscar(mapa, mestre).andExpect(jsonPath("$.fichas", hasSize(1)));
        postar(campanha + "/combate/desfazer", mestre, "");
        buscar(mapa, mestre).andExpect(jsonPath("$.fichas", hasSize(2)));
        apagar(campanha + "/combate", mestre);
        buscar(mapa, mestre).andExpect(jsonPath("$.fichas", hasSize(0)));
    }

    @Test
    void soOMestreMudaOMapaMasTodosMarcamUmPonto() throws Exception {
        enviarImagem(pedro, ImagemDoMapaTest.branca(10, 10, "png")).andExpect(status().isForbidden());
        apagar(mapa + "/imagem", pedro).andExpect(status().isForbidden());
        trocar(mapa + "/grade", pedro, "{ \"largura\": 10, \"altura\": 10 }").andExpect(status().isForbidden());
        trocar(mapa + "/nevoa", pedro, "{ \"ligada\": false }").andExpect(status().isForbidden());
        enviarImagem(mestre, "texto".getBytes()).andExpect(status().isUnprocessableContent());

        postar(mapa + "/ponto", pedro, "{ \"x\": 3, \"y\": 3 }").andExpect(status().isNoContent());
        postar(mapa + "/ponto", pedro, "{ \"x\": 30, \"y\": 3 }").andExpect(status().isBadRequest());
        String bia = novoJogador("Bia");
        postar(mapa + "/ponto", bia, "{ \"x\": 3, \"y\": 3 }").andExpect(status().isForbidden());
        buscar(mapa + "/imagem", bia).andExpect(status().isForbidden());
    }

    @Test
    void mudarAGradeLevaAsFichasParaDentro() throws Exception {
        postar(mapa + "/fichas", mestre, "{ \"nome\": \"Baú\", \"x\": 19, \"y\": 14 }");
        trocar(mapa + "/grade", mestre, "{ \"largura\": 10, \"altura\": 8 }").andExpect(jsonPath("$.fichas[0].x").value(9))
                .andExpect(jsonPath("$.fichas[0].y").value(7));
        trocar(mapa + "/grade", mestre, "{ \"largura\": 60, \"altura\": 8 }").andExpect(status().isUnprocessableContent());
    }
}
