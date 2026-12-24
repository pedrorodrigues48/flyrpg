package br.com.flyrpg.comum.seguranca;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

/** O codificador de senhas de verdade: os testes da API usam um mais barato (SenhasRapidas). */
class ConfiguracaoDeSegurancaTest {

    @Test
    void aSenhaEhGuardadaComBcryptDeCusto10() {
        PasswordEncoder codificador = new ConfiguracaoDeSeguranca().codificadorDeSenha();

        String hash = codificador.encode("dado-de-vinte");

        assertThat(hash).startsWith("{bcrypt}$2a$10$");
        assertThat(codificador.matches("dado-de-vinte", hash)).isTrue();
        assertThat(codificador.matches("outra-senha", hash)).isFalse();
    }
}
