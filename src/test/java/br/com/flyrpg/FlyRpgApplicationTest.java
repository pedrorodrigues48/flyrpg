package br.com.flyrpg;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class FlyRpgApplicationTest extends ApiTest {

    @Test
    void aAplicacaoSobeLigadaNoPostgres() {
        String versao = banco.queryForObject("select version()", String.class);

        assertThat(versao).startsWith("PostgreSQL 18");
    }

    @Test
    void oFlywayRodouAntesDaAplicacaoSubir() {
        Integer migracoes = banco.queryForObject(
                "select count(*) from flyway_schema_history where success", Integer.class);

        assertThat(migracoes).isPositive();
    }
}
