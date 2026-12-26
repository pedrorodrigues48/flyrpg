package br.com.flyrpg.caracteristica;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.ApiTest;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** A V26: quem já existia fica com os números de antes; quem nasce depois já conta com as características. */
class MigracaoDasCaracteristicasTest extends ApiTest {

    private static final String SCHEMA = "migracao";
    private static final String PERSONAGEM = """
            insert into %s.personagem (dono_id, nome, raca, classe, antecedente, nivel, forca, destreza,
                constituicao, inteligencia, sabedoria, carisma, pv_base, pv_atual, criado_em)
            values (1, '%s', 'humano', 'barbaro', 'acolito', 5, 16, 14, 14, 10, 10, 10, 40, 33, now())
            """;

    @Autowired
    DataSource fonteDeDados;

    @AfterEach
    void limpar() {
        banco.execute("drop schema if exists " + SCHEMA + " cascade");
    }

    @Test
    void soQuemJaExistiaFicaDeForaDaConta() {
        limpar();
        flyway("25").migrate();
        banco.execute("insert into " + SCHEMA + ".usuario (email, senha_hash, nome, criado_em) values ('a@b.c', 'x', 'Ana', now())");
        banco.execute(PERSONAGEM.formatted(SCHEMA, "Antigo"));
        flyway("26").migrate();
        banco.execute(PERSONAGEM.formatted(SCHEMA, "Novo"));
        assertThat(banco.queryForList("select nome || ' ' || nivel || ' ' || pv_atual || ' ' || caracteristicas_na_conta "
                + "|| ' ' || coalesce(subclasse, '-') from " + SCHEMA + ".personagem order by id", String.class))
                .containsExactly("Antigo 5 33 false -", "Novo 5 33 true -");
    }

    private Flyway flyway(String ate) {
        return Flyway.configure().dataSource(fonteDeDados).schemas(SCHEMA).target(ate).load();
    }
}
