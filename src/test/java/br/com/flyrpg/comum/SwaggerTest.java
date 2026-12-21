package br.com.flyrpg.comum;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.Test;

class SwaggerTest extends ApiTest {

    @Test
    void aDocumentacaoAbreSemLogin() throws Exception {
        api.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("FlyRPG API"))
                .andExpect(jsonPath("$.paths['/api/contas/login']").exists());
    }

    @Test
    void aDocumentacaoTemOBotaoDeColarOToken() throws Exception {
        api.perform(get("/v3/api-docs"))
                .andExpect(jsonPath("$.components.securitySchemes.token.scheme").value("bearer"));
    }

    @Test
    void aTelaDoSwaggerAbreNoNavegador() throws Exception {
        api.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }
}
