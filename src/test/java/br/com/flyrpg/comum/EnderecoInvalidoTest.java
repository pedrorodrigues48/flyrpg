package br.com.flyrpg.comum;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class EnderecoInvalidoTest extends ApiTest {

    @Test
    @DisplayName("Um id que não é número responde 400 em português, não a mensagem do Spring")
    void idQueNaoENumero() throws Exception {
        buscar("/api/personagens/abc/ficha", novoJogador("Lia"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Endereço inválido: abc não serve aqui"));
    }
}
