package br.com.flyrpg;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
@Import(BancoDeTeste.class)
class FlyRpgApplicationTest {

    @Autowired
    JdbcTemplate banco;

    @Test
    void aAplicacaoSobeLigadaNoPostgres() {
        String versao = banco.queryForObject("select version()", String.class);

        assertThat(versao).startsWith("PostgreSQL 18");
    }

    @Test
    void oFlywayRodouAntesDaAplicacaoSubir() {
        Integer tabelas = banco.queryForObject(
                "select count(*) from information_schema.tables where table_name = 'flyway_schema_history'",
                Integer.class);

        assertThat(tabelas).isEqualTo(1);
    }
}
