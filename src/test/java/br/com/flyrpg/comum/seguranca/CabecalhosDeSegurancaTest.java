package br.com.flyrpg.comum.seguranca;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class CabecalhosDeSegurancaTest extends ApiTest {

    @ParameterizedTest
    @DisplayName("Telas e API: o navegador só carrega o que é do próprio site")
    @ValueSource(strings = {"/op/personagens/3", "/sw.js", "/api/compendio/racas", "/api/contas/eu"})
    void politicaDeConteudo(String endereco) throws Exception {
        api.perform(get(endereco))
                .andExpect(header().string("Content-Security-Policy", ConfiguracaoDeSeguranca.POLITICA_DE_CONTEUDO));
    }

    @Test
    @DisplayName("Em https o navegador aprende a nunca voltar para o http")
    void hsts() throws Exception {
        api.perform(get("/entrar").secure(true))
                .andExpect(header().string("Strict-Transport-Security", containsString("max-age=31536000")));
        api.perform(get("/entrar")).andExpect(header().doesNotExist("Strict-Transport-Security"));
    }
}
