package br.com.flyrpg.conta;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.TestPropertySource;

/** O cadastro aberto é o padrão, conferido em ContaApiTest. */
@TestPropertySource(properties = "flyrpg.cadastro=fechado")
class CadastroFechadoTest extends ApiTest {

    @Autowired
    UsuarioRepository usuarios;

    @Autowired
    PasswordEncoder senhas;

    @Test
    @DisplayName("Fechado, ninguém cria conta, nem descobre quem já tem")
    void ninguemCriaConta() throws Exception {
        usuarios.save(new Usuario("lia@flyrpg.dev", senhas.encode(SENHA), "Lia"));

        for (String email : new String[] {"nova@flyrpg.dev", "lia@flyrpg.dev"}) {
            postar("/api/contas", null, """
                    { "email": "%s", "senha": "%s", "nome": "Nova" }
                    """.formatted(email, SENHA))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.detail").value("O cadastro está fechado."));
        }
        assertThat(usuarios.count()).isOne();
    }

    @Test
    @DisplayName("Fechado, quem já tem conta entra normalmente")
    void quemTemContaEntra() throws Exception {
        usuarios.save(new Usuario("lia@flyrpg.dev", senhas.encode(SENHA), "Lia"));

        postar("/api/contas/login", null, """
                { "email": "lia@flyrpg.dev", "senha": "%s" }
                """.formatted(SENHA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }
}
