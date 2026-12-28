package br.com.flyrpg.comum.seguranca;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** As telas de mentira estão em src/test/resources/static. */
class TelasDoSiteTest extends ApiTest {

    @ParameterizedTest
    @DisplayName("O endereço de uma tela abre direto, sem login, e o navegador sempre pergunta se mudou")
    @ValueSource(strings = {"/entrar", "/op/personagens/3", "/op/personagens/3/imprimir", "/index.html"})
    void telaAbertaDireto(String endereco) throws Exception {
        api.perform(get(endereco))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("telas de mentira")))
                .andExpect(header().string("Cache-Control", "no-cache"));
    }

    @Test
    void aRaizAbreAsTelas() throws Exception {
        api.perform(get("/")).andExpect(status().isOk()).andExpect(forwardedUrl("index.html"));
    }

    @Test
    void oServiceWorkerNaoFicaGuardado() throws Exception {
        api.perform(get("/sw.js")).andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-cache"));
    }

    @Test
    void osArquivosDeAssetsFicamGuardadosPorUmAno() throws Exception {
        api.perform(get("/assets/tela-abc123.js"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "max-age=31536000, public, immutable"));
    }

    @ParameterizedTest
    @DisplayName("Arquivo que não existe é 404, e não a página")
    @ValueSource(strings = {"/assets/velho.js", "/nada.png", "/ws/nada", "/v3/nada", "/swagger-ui/nada"})
    void arquivoQueNaoExiste(String endereco) throws Exception {
        api.perform(get(endereco)).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Endereço de /api que não existe continua 404 em JSON com login, e 401 sem")
    void apiQueNaoExiste() throws Exception {
        buscar("/api/nada", novoJogador("Lia"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.status").value(404));
        api.perform(get("/api/nada")).andExpect(status().isUnauthorized());
        api.perform(get("/api")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Fora de /api, sem login só dá para ler")
    void soLeitura() throws Exception {
        api.perform(post("/entrar")).andExpect(status().isUnauthorized());
    }
}
