package br.com.flyrpg.banco;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.ApiTest;
import java.util.List;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** Quem já jogava antes de uma migração não perde nada. Roda num schema à parte, com os dados no formato antigo. */
class MigracaoTest extends ApiTest {

    private static final String SCHEMA = "antigo";

    @Autowired
    DataSource fonte;

    @BeforeEach
    @AfterEach
    void semSobras() {
        banco.execute("drop schema if exists " + SCHEMA + " cascade");
    }

    private void migrarAte(String versao) {
        Flyway.configure().dataSource(fonte).schemas(SCHEMA).defaultSchema(SCHEMA).target(versao).load().migrate();
    }

    @Test
    void aArmaduraEOEscudoVestidosViramItensEmUso() {
        migrarAte("24");
        banco.execute("""
                insert into antigo.usuario (email, senha_hash, nome, criado_em) values ('a@a.a', 'x', 'Ana', now());
                insert into antigo.personagem (dono_id, sistema, nome, raca, classe, antecedente, nivel, forca, destreza,
                    constituicao, inteligencia, sabedoria, carisma, pv_base, pv_atual, criado_em, armadura_vestida, com_escudo)
                values (1, 'DND_5E', 'Thorin', 'humano', 'guerreiro', 'acolito', 1, 10, 10, 10, 10, 10, 10, 10, 10, now(), 'cota-de-malha', true),
                       (1, 'DND_5E', 'Elara', 'humano', 'mago', 'acolito', 1, 10, 10, 10, 10, 10, 10, 6, 6, now(), null, false);
                insert into antigo.item_inventario (personagem_id, codigo, nome, categoria, peso_unitario_lb, quantidade)
                values (1, 'cota-de-malha', 'Cota de Malha', 'ARMADURA', 55, 1), (1, 'escudo', 'Escudo', 'ARMADURA', 6, 1),
                       (1, 'couro', 'Couro', 'ARMADURA', 10, 1), (2, 'escudo', 'Escudo', 'ARMADURA', 6, 1);
                """);

        migrarAte("25");

        List<String> emUso = banco.queryForList(
                "select personagem_id || ' ' || codigo from antigo.item_inventario where em_uso order by codigo", String.class);
        assertThat(emUso).containsExactly("1 cota-de-malha", "1 escudo");
        assertThat(banco.queryForObject("select count(*) from antigo.item_inventario where sintonizado", Integer.class)).isZero();
    }
}
