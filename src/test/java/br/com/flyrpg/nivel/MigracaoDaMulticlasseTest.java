package br.com.flyrpg.nivel;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.ApiTest;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** A V27: as magias ganham a classe do dono, os espaços do Bruxo viram de pacto, e o resto fica como estava. */
class MigracaoDaMulticlasseTest extends ApiTest {

    private static final String SCHEMA = "migracao";

    @Autowired
    DataSource fonteDeDados;

    @AfterEach
    void limpar() {
        banco.execute("drop schema if exists " + SCHEMA + " cascade");
    }

    @Test
    void quemJaExistiaContinuaIgual() {
        limpar();
        flyway("26").migrate();
        banco.execute("insert into migracao.usuario (email, senha_hash, nome, criado_em) values ('a@b.c', 'x', 'Ana', now())");
        personagem("Mago", "mago");
        personagem("Bruxo", "bruxo");
        banco.execute("insert into migracao.magia_do_personagem (personagem_id, magia, truque) "
                + "values (1, 'luz', true), (2, 'escudo', false)");
        banco.execute("insert into migracao.espaco_de_magia_usado (personagem_id, circulo, usados) values (1, 1, 2), (2, 3, 1)");

        flyway("27").migrate();

        assertThat(banco.queryForList("select personagem_id || ' ' || classe || ' ' || magia || ' ' || truque "
                + "from migracao.magia_do_personagem order by 1", String.class))
                .containsExactly("1 mago luz true", "2 bruxo escudo false");
        assertThat(banco.queryForList("select personagem_id || ' ' || de_pacto || ' ' || circulo || ' ' || usados "
                + "from migracao.espaco_de_magia_usado order by 1", String.class))
                .containsExactly("1 false 1 2", "2 true 3 1");
        assertThat(banco.queryForList("select nivel || ' ' || pv_atual || ' ' || avanco || ' ' || xp || ' ' || inspiracao "
                + "from migracao.personagem", String.class)).containsOnly("5 33 MARCOS 0 false");
        assertThat(banco.queryForObject("select count(*) from migracao.classe_do_personagem", Integer.class)).isZero();
    }

    private void personagem(String nome, String classe) {
        banco.execute("""
                insert into migracao.personagem (dono_id, nome, raca, classe, antecedente, nivel, forca, destreza,
                    constituicao, inteligencia, sabedoria, carisma, pv_base, pv_atual, criado_em)
                values (1, '%s', 'humano', '%s', 'acolito', 5, 16, 14, 14, 10, 10, 10, 40, 33, now())
                """.formatted(nome, classe));
    }

    private Flyway flyway(String ate) {
        return Flyway.configure().dataSource(fonteDeDados).schemas(SCHEMA).target(ate).load();
    }
}
