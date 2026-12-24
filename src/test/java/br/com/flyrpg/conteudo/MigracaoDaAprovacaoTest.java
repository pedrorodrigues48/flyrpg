package br.com.flyrpg.conteudo;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.ApiTest;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/** A V28: o que já estava aprovado conta como aprovado do jeito que está; o que espera resposta continua esperando. */
class MigracaoDaAprovacaoTest extends ApiTest {

    @Autowired
    DataSource fonteDeDados;

    @AfterEach
    void limpar() {
        banco.execute("drop schema if exists migracao cascade");
    }

    @Test
    void guardaOQueJaEstavaAprovado() {
        limpar();
        flyway("27").migrate();
        banco.execute("insert into migracao.usuario (email, senha_hash, nome, criado_em) values ('a@b.c', 'x', 'Ana', now())");
        banco.execute("insert into migracao.campanha (nome, codigo_convite, criado_em) values ('A Mina', 'ABC', now())");
        for (String codigo : new String[] {"a", "b"}) {
            banco.execute("insert into migracao.conteudo (tipo, codigo, nome, dados, efeitos, origem, dono_id, criado_em) values "
                    + "('ITEM', '" + codigo + "', 'Item', '{\"pesoEmLibras\": 2}', '[]', 'USUARIO', 1, now())");
        }
        banco.execute("""
                insert into migracao.conteudo_na_campanha (conteudo_id, campanha_id, situacao, criado_em)
                select id, 1, case codigo when 'a' then 'APROVADO' else 'PENDENTE' end, now() from migracao.conteudo""");

        flyway("28").migrate();

        assertThat(banco.queryForList("select situacao || ' ' || coalesce(aprovado_como #>> '{dados,pesoEmLibras}', '-') "
                + "from migracao.conteudo_na_campanha order by 1", String.class)).containsExactly("APROVADO 2", "PENDENTE -");
    }

    private Flyway flyway(String ate) {
        return Flyway.configure().dataSource(fonteDeDados).schemas("migracao").target(ate).load();
    }
}
