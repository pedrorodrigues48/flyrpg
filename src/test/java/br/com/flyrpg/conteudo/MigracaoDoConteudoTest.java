package br.com.flyrpg.conteudo;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.ApiTest;
import java.util.List;
import javax.sql.DataSource;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * A V23 com dados de antes dela: um banco na V22 (num schema à parte), com monstros e itens próprios
 * de duas pessoas, sobe para a V23 e nada se perde.
 */
class MigracaoDoConteudoTest extends ApiTest {

    private static final String SCHEMA = "migracao";

    @Autowired
    DataSource fonteDeDados;

    @BeforeEach
    void umBancoNaV22() {
        banco.execute("drop schema if exists " + SCHEMA + " cascade");
        flyway("22").migrate();
        executar("""
                insert into usuario (email, senha_hash, nome, criado_em) values
                  ('ana@flyrpg.dev', 'x', 'Ana', now()), ('pedro@flyrpg.dev', 'x', 'Pedro', now());
                insert into campanha (nome, codigo_convite, criado_em) values
                  ('Mina', 'AAAA', now()), ('Ilhas', 'BBBB', now());
                insert into membro_campanha (campanha_id, usuario_id, papel, entrou_em) values
                  (1, 2, 'JOGADOR', now()), (1, 1, 'MESTRE', now()), (2, 2, 'MESTRE', now());
                insert into monstro_proprio (campanha_id, nome, tamanho, tipo, alinhamento, classe_de_armadura, pv,
                    dados_de_vida, deslocamento, forca, destreza, constituicao, inteligencia, sabedoria, carisma,
                    nd, acoes, criado_em) values
                  (1, 'Goblin Chefe', 'Pequeno', 'Humanoide', 'Neutro', 17, 21, '6d6', 30, 10, 14, 11, 12, 8, 9,
                   '1', 'Cimitarra. "Zás!"', '2026-01-02T03:04:05Z'),
                  (2, 'Goblin Chefe', 'Grande', 'Fera', '', 12, 40, '', 50, 18, 10, 16, 3, 12, 6, '1/2', '', now());
                insert into encontro (campanha_id, nome, criado_em) values (1, 'Emboscada', now());
                insert into encontro_criatura (encontro_id, codigo_srd, monstro_proprio_id, quantidade) values
                  (1, 'goblin', null, 3), (1, null, 1, 2);
                """);
        for (int dono : new int[] {2, 2, 1}) { // Thorin e Elara são do Pedro; Caio, da Ana
            executar("""
                    insert into personagem (dono_id, nome, raca, classe, antecedente, nivel, forca, destreza,
                        constituicao, inteligencia, sabedoria, carisma, pv_base, pv_atual, criado_em)
                    values (%d, 'Alguém', 'humano', 'guerreiro', 'acolito', 1, 10, 10, 10, 10, 10, 10, 10, 10, now())
                    """.formatted(dono));
        }
        executar("""
                insert into item_inventario (personagem_id, codigo, nome, categoria, peso_unitario_lb, quantidade) values
                  (1, 'proprio-mapa', 'Mapa', 'PROPRIO', 0.5, 1),
                  (1, 'tocha', 'Tocha', 'EQUIPAMENTO', 1, 5),
                  (2, 'proprio-mapa', 'Mapa', 'PROPRIO', 0.5, 2),
                  (3, 'proprio-mapa', 'Mapa', 'PROPRIO', 3, 4);
                """);
        flyway("23").migrate();
    }

    @AfterEach
    void limpar() {
        banco.execute("drop schema if exists " + SCHEMA + " cascade");
    }

    private Flyway flyway(String ate) {
        return Flyway.configure().dataSource(fonteDeDados).schemas(SCHEMA).target(ate).load();
    }

    /** Roda dentro do schema da migração, sem deixar o resto da conexão apontando para ele. */
    private void executar(String sql) {
        banco.execute("begin; set local search_path to " + SCHEMA + "; " + sql + "; commit;");
    }

    private List<String> linhas(String sql) {
        return banco.queryForList(sql.replace("@", SCHEMA + "."), String.class);
    }

    @Test
    void cadaMonstroViraConteudoDoMestreAprovadoNaCampanhaDele() {
        assertThat(linhas("""
                select c.nome || ' / dono ' || c.dono_id || ' / campanha ' || l.campanha_id || ' / ' || l.situacao
                  from @conteudo c join @conteudo_na_campanha l on l.conteudo_id = c.id
                 where c.tipo = 'MONSTRO' and c.origem = 'USUARIO' order by c.id
                """)).containsExactly(
                "Goblin Chefe / dono 1 / campanha 1 / APROVADO", "Goblin Chefe / dono 2 / campanha 2 / APROVADO");
    }

    @Test
    void osNumerosDoMonstroSaoOsMesmos() {
        assertThat(linhas("select dados::text from @conteudo where tipo = 'MONSTRO' order by id limit 1").getFirst())
                .contains("\"pv\": 21", "\"classeDeArmadura\": 17", "\"dadosDeVida\": \"6d6\"", "\"nd\": \"1\"",
                        "\"deslocamento\": 30", "\"destreza\": 14", "\"constituicao\": 11", "\"inteligencia\": 12",
                        "\"sabedoria\": 8", "\"carisma\": 9", "\"forca\": 10", "Zás!", "\"alinhamento\": \"Neutro\"",
                        "\"tamanho\": \"Pequeno\"", "\"tipo\": \"Humanoide\"");
        assertThat(linhas("select criado_em at time zone 'UTC' || '' from @conteudo where tipo = 'MONSTRO' order by id limit 1"))
                .containsExactly("2026-01-02 03:04:05");
    }

    @Test
    void oEncontroContinuaComOsMesmosMonstros() {
        assertThat(linhas("""
                select ec.quantidade || 'x ' || coalesce(ec.codigo_srd, c.nome || ' do dono ' || c.dono_id)
                  from @encontro_criatura ec left join @conteudo c on c.id = ec.conteudo_id order by ec.id
                """)).containsExactly("3x goblin", "2x Goblin Chefe do dono 1");
    }

    @Test
    void oMesmoItemDaMesmaPessoaViraUmConteudoSoEOsDeOutraFicamSeparados() {
        assertThat(linhas("""
                select dono_id || ' ' || codigo || ' ' || (dados->>'pesoEmLibras') from @conteudo
                 where tipo = 'ITEM' order by id
                """)).containsExactly("2 proprio-mapa 0.5", "1 proprio-mapa-i4 3");
    }

    @Test
    void cadaInventarioApontaParaOConteudoDoSeuDonoSemMudarOResto() {
        assertThat(linhas("""
                select i.personagem_id || ' ' || i.nome || ' ' || i.quantidade || ' '
                       || coalesce('dono ' || c.dono_id, 'do SRD')
                  from @item_inventario i left join @conteudo c on c.codigo = i.codigo and c.tipo = 'ITEM' order by i.id
                """)).containsExactly("1 Mapa 1 dono 2", "1 Tocha 5 do SRD", "2 Mapa 2 dono 2", "3 Mapa 4 dono 1");
    }
}
