package br.com.flyrpg;

import java.util.Map;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.DelegatingPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * O BCrypt é lento de propósito, e quase todo teste da API cadastra e entra com alguém.
 * Aqui ele é o mesmo, com o menor custo possível. O custo de verdade é conferido em
 * ConfiguracaoDeSegurancaTest.
 */
@TestConfiguration(proxyBeanMethods = false)
public class SenhasRapidas {

    private static final int MENOR_CUSTO = 4;

    @Bean
    @Primary
    PasswordEncoder senhasRapidas() {
        return new DelegatingPasswordEncoder("bcrypt", Map.of("bcrypt", new BCryptPasswordEncoder(MENOR_CUSTO)));
    }
}
