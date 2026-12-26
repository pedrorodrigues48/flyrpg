package br.com.flyrpg.criacao;

import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.ClasseDoArquivo;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.Dados;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.EspacoGasto;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.ItemDoArquivo;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.MagiaDoArquivo;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.Pagina;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.Uso;
import br.com.flyrpg.criacao.dto.ArquivoDoPersonagem.Vida;
import br.com.flyrpg.personagem.Avanco;
import br.com.flyrpg.personagem.dto.AtributosDto;
import br.com.flyrpg.regras.dnd5e.Bolsa;
import br.com.flyrpg.regras.dnd5e.CategoriaDeItem;
import br.com.flyrpg.regras.dnd5e.Condicao;
import br.com.flyrpg.regras.dnd5e.Pericia;
import br.com.flyrpg.retrato.Imagem;
import jakarta.persistence.EntityManager;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Lê e grava o personagem inteiro, de todas as tabelas de uma vez. Fala SQL direto porque cada tabela é de um módulo,
 * e duplicar não pode depender de nenhum deles lembrar. O DuplicarApiTest compara tabela por tabela: quem criar uma
 * tabela nova do personagem e esquecer daqui vê o teste acusar.
 */
@Component
class PersonagemNoBanco {

    private final JdbcClient banco;
    private final EntityManager jpa;

    PersonagemNoBanco(JdbcClient banco, EntityManager jpa) {
        this.banco = banco;
        this.jpa = jpa;
    }

    Dados ler(long id) {
        jpa.flush();
        Map<String, Object> p = banco.sql("select p.nome, d.* from personagem p join personagem_dnd5e d on d.personagem_id = p.id"
                + " where p.id = ?").param(id).query().singleRow();
        List<ClasseDoArquivo> outras = banco.sql("select classe, nivel, subclasse, dados_de_vida_gastos from classe_do_personagem"
                        + " where personagem_id = ? order by posicao").param(id)
                .query((l, n) -> new ClasseDoArquivo(l.getString(1), l.getInt(2), l.getString(3), l.getInt(4))).list();
        List<ClasseDoArquivo> classes = new ArrayList<>();
        classes.add(new ClasseDoArquivo((String) p.get("classe"),
                numero(p, "nivel") - outras.stream().mapToInt(ClasseDoArquivo::nivel).sum(),
                (String) p.get("subclasse"), numero(p, "dados_de_vida_gastos")));
        classes.addAll(outras);

        Map<String, List<String>> escolhas = new LinkedHashMap<>();
        banco.sql("select caracteristica, opcao from escolha_do_personagem where personagem_id = ? order by caracteristica, posicao")
                .param(id).query(l -> {
                    escolhas.computeIfAbsent(l.getString(1), c -> new ArrayList<>()).add(l.getString(2));
                });

        return new Dados((String) p.get("nome"), (String) p.get("raca"), (String) p.get("antecedente"), classes,
                new AtributosDto(numero(p, "forca"), numero(p, "destreza"), numero(p, "constituicao"),
                        numero(p, "inteligencia"), numero(p, "sabedoria"), numero(p, "carisma")),
                numero(p, "pv_base"),
                new Vida(numero(p, "pv_atual"), numero(p, "pv_temporario"), numero(p, "sucessos_contra_morte"),
                        numero(p, "falhas_contra_morte"), (boolean) p.get("morto"), numero(p, "exaustao"),
                        valores("condicao_ativa", "condicao", id, Condicao.class)),
                new Bolsa(numero(p, "pc"), numero(p, "pp"), numero(p, "pe"), numero(p, "po"), numero(p, "pl")),
                Avanco.valueOf((String) p.get("avanco")), numero(p, "xp"), (boolean) p.get("inspiracao"),
                (boolean) p.get("caracteristicas_na_conta"),
                valores("pericia_do_personagem", "pericia", id, Pericia.class),
                textos("talento_do_personagem", "talento", id), textos("idioma_do_personagem", "idioma", id),
                textos("ferramenta_do_personagem", "ferramenta", id), escolhas,
                banco.sql("select caracteristica, gastos, ativa from uso_de_caracteristica where personagem_id = ? order by 1")
                        .param(id).query((l, n) -> new Uso(l.getString(1), l.getInt(2), l.getBoolean(3))).list(),
                banco.sql("select classe, magia, truque from magia_do_personagem where personagem_id = ? order by 1, 3 desc, 2")
                        .param(id).query((l, n) -> new MagiaDoArquivo(l.getString(1), l.getString(2), l.getBoolean(3))).list(),
                banco.sql("select circulo, usados, de_pacto from espaco_de_magia_usado where personagem_id = ? order by 3, 1")
                        .param(id).query((l, n) -> new EspacoGasto(l.getInt(1), l.getInt(2), l.getBoolean(3))).list(),
                (String) p.get("concentrando_em"),
                banco.sql("select codigo, nome, categoria, peso_unitario_lb, quantidade, em_uso, sintonizado, cargas_gastas"
                                + " from item_inventario where personagem_id = ? order by id").param(id)
                        .query((l, n) -> new ItemDoArquivo(l.getString(1), l.getString(2), CategoriaDeItem.valueOf(l.getString(3)),
                                l.getDouble(4), l.getInt(5), l.getBoolean(6), l.getBoolean(7), l.getInt(8))).list(),
                banco.sql("select titulo, texto, criado_em, atualizado_em from anotacao where personagem_id = ? order by criado_em, id")
                        .param(id).query((l, n) -> new Pagina(l.getString(1), l.getString(2), l.getTimestamp(3).toInstant(),
                                l.getTimestamp(4).toInstant())).list(),
                banco.sql("select imagem from retrato where personagem_id = ?").param(id)
                        .query((l, n) -> l.getBytes(1)).optional().orElse(null));
    }

    /** Quem chama já conferiu os dados. */
    long gravar(long donoId, Dados d) {
        jpa.flush();
        ClasseDoArquivo primeira = d.classes().getFirst();
        AtributosDto a = d.atributos();
        Vida v = d.vida();
        Bolsa m = d.moedas();
        long id = banco.sql("insert into personagem (dono_id, sistema, nome, criado_em) values (?, 'DND_5E', ?, now()) returning id")
                .params(donoId, d.nome()).query(Long.class).single();
        banco.sql("insert into personagem_dnd5e (personagem_id, raca, classe, antecedente, nivel, forca, destreza,"
                        + " constituicao, inteligencia, sabedoria, carisma, pv_base, pv_atual, pc, pp, pe, po, pl,"
                        + " concentrando_em, pv_temporario, sucessos_contra_morte, falhas_contra_morte, morto,"
                        + " dados_de_vida_gastos, exaustao, subclasse, caracteristicas_na_conta, inspiracao, avanco, xp)"
                        + " values (" + "?, ".repeat(29) + "?)")
                .params(java.util.Arrays.asList(id, d.raca(), primeira.classe(), d.antecedente(),
                        d.classes().stream().mapToInt(ClasseDoArquivo::nivel).sum(), a.forca(), a.destreza(),
                        a.constituicao(), a.inteligencia(), a.sabedoria(), a.carisma(), d.pvBase(), v.pv(),
                        m.pc(), m.pp(), m.pe(), m.po(), m.pl(), d.concentrandoEm(), v.temporarios(), v.sucessos(), v.falhas(),
                        v.morto(), primeira.dadosDeVidaGastos(), v.exaustao(), primeira.subclasse(),
                        d.caracteristicasNaConta(), d.inspiracao(), d.avanco().name(), d.xp()))
                .update();

        for (int i = 1; i < d.classes().size(); i++) {
            ClasseDoArquivo c = d.classes().get(i);
            por("classe_do_personagem (personagem_id, posicao, classe, nivel, subclasse, dados_de_vida_gastos)",
                    id, i - 1, c.classe(), c.nivel(), c.subclasse(), c.dadosDeVidaGastos());
        }
        porCada("condicao_ativa", id, v.condicoes().stream().map(Enum::name).toList());
        porCada("pericia_do_personagem", id, d.pericias().stream().map(Enum::name).toList());
        porCada("talento_do_personagem", id, d.talentos());
        porCada("idioma_do_personagem", id, d.idiomas());
        porCada("ferramenta_do_personagem", id, d.ferramentas());
        d.escolhas().forEach((caracteristica, opcoes) -> {
            for (int i = 0; i < opcoes.size(); i++) {
                por("escolha_do_personagem (personagem_id, caracteristica, opcao, posicao)", id, caracteristica, opcoes.get(i), i);
            }
        });
        d.usos().forEach(u -> por("uso_de_caracteristica (personagem_id, caracteristica, gastos, ativa)",
                id, u.caracteristica(), u.gastos(), u.ativa()));
        d.magias().forEach(g -> por("magia_do_personagem (personagem_id, classe, magia, truque)",
                id, g.classe(), g.magia(), g.truque()));
        d.espacosGastos().forEach(e -> por("espaco_de_magia_usado (personagem_id, circulo, usados, de_pacto)",
                id, e.circulo(), e.usados(), e.dePacto()));
        d.itens().forEach(i -> por("item_inventario (personagem_id, codigo, nome, categoria, peso_unitario_lb, quantidade,"
                        + " em_uso, sintonizado, cargas_gastas)", id, i.codigo(), i.nome(), i.categoria().name(), i.pesoEmLibras(),
                i.quantidade(), i.emUso(), i.sintonizado(), i.cargasGastas()));
        d.diario().forEach(g -> por("anotacao (personagem_id, titulo, texto, criado_em, atualizado_em)",
                id, g.titulo(), g.texto(), data(g.criadaEm()), data(g.mudadaEm())));
        if (d.retrato() != null) {
            Imagem imagem = Imagem.de(d.retrato());
            por("retrato (personagem_id, tipo, imagem, atualizado_em)", id, imagem.tipo(), imagem.bytes(), data(null));
        }
        return id;
    }

    /** Para a cópia também poder desfazer os níveis. No arquivo isso não vai: são códigos de outra conta. */
    void copiarNiveisDesfaziveis(long de, long para) {
        banco.sql("insert into nivel_desfazivel (personagem_id, nivel, antes, criado_em)"
                + " select ?, nivel, antes, criado_em from nivel_desfazivel where personagem_id = ?").params(para, de).update();
    }

    private void por(String tabela, Object... valores) {
        banco.sql("insert into " + tabela + " values (" + "?, ".repeat(valores.length - 1) + "?)")
                .params(java.util.Arrays.asList(valores)).update();
    }

    private void porCada(String tabela, long id, Collection<String> valores) {
        valores.forEach(valor -> banco.sql("insert into " + tabela + " values (?, ?)").params(id, valor).update());
    }

    private static Timestamp data(Instant quando) {
        return Timestamp.from(quando == null ? Instant.now() : quando);
    }

    private static int numero(Map<String, Object> linha, String coluna) {
        return ((Number) linha.get(coluna)).intValue();
    }

    private Set<String> textos(String tabela, String coluna, long id) {
        return new TreeSet<>(banco.sql("select " + coluna + " from " + tabela + " where personagem_id = ?").param(id)
                .query(String.class).list());
    }

    private <E extends Enum<E>> Set<E> valores(String tabela, String coluna, long id, Class<E> tipo) {
        Set<E> valores = new TreeSet<>();
        textos(tabela, coluna, id).forEach(texto -> valores.add(Enum.valueOf(tipo, texto)));
        return valores;
    }
}
