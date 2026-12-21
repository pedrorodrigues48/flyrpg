package br.com.flyrpg;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

/**
 * Sobe um PostgreSQL de verdade no Docker para os testes, com a mesma versão
 * do docker-compose.yml. O @ServiceConnection passa endereço, usuário e senha
 * pro Spring. Os testes que usam o banco colocam @Import(BancoDeTeste.class).
 */
@TestConfiguration(proxyBeanMethods = false)
public class BancoDeTeste {

    @Bean
    @ServiceConnection
    PostgreSQLContainer postgres() {
        return new PostgreSQLContainer("postgres:18-alpine");
    }
}
