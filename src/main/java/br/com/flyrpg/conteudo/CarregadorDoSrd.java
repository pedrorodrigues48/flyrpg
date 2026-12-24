package br.com.flyrpg.conteudo;

import br.com.flyrpg.regras.dnd5e.Armadura;
import br.com.flyrpg.regras.dnd5e.CategoriaDeItem;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.srd.Antecedentes;
import br.com.flyrpg.regras.dnd5e.srd.Armaduras;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Equipamentos;
import br.com.flyrpg.regras.dnd5e.srd.Magias;
import br.com.flyrpg.regras.dnd5e.srd.Monstros;
import br.com.flyrpg.regras.dnd5e.srd.Racas;
import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Copia o catálogo do SRD para a tabela conteudo, toda vez que a API sobe. Raças, classes e antecedentes
 * moram no código; o que é grande (armas...) vem dos arquivos de resources/srd.
 * Só grava o que é novo ou mudou. Não encosta no que as pessoas criaram.
 */
@Component
public class CarregadorDoSrd {

    public static final String FONTE = "SRD 5.1";

    private record Linha(TipoDeConteudo tipo, String codigo, String nome, Map<String, Object> dados) {
    }

    private final JdbcTemplate banco;
    private final ConversorDeDados conversor;
    private final JsonMapper json;

    public CarregadorDoSrd(JdbcTemplate banco, ConversorDeDados conversor, JsonMapper json) {
        this.banco = banco;
        this.conversor = conversor;
        this.json = json;
    }

    @PostConstruct
    public void carregar() {
        List<Object[]> valores = linhas().stream()
                .map(l -> new Object[] {l.tipo().name(), l.codigo(), l.nome(), FONTE, json.writeValueAsString(l.dados())})
                .toList();
        banco.batchUpdate("""
                insert into conteudo (tipo, codigo, nome, origem, fonte, dados) values (?, ?, ?, 'SRD', ?, ?::jsonb)
                on conflict (sistema, tipo, codigo) do update
                   set nome = excluded.nome, fonte = excluded.fonte, dados = excluded.dados, atualizado_em = now()
                 where conteudo.origem = 'SRD'
                   and (conteudo.nome, conteudo.fonte, conteudo.dados)
                       is distinct from (excluded.nome, excluded.fonte, excluded.dados)
                """, valores);
    }

    private List<Linha> linhas() {
        List<Linha> linhas = new ArrayList<>();
        Racas.todas().forEach(r -> linhas.add(linha(TipoDeConteudo.RACA, r.codigo(), r.nome(), r)));
        Classes.todas().forEach(c -> linhas.add(linha(TipoDeConteudo.CLASSE, c.codigo(), c.nome(), c)));
        Antecedentes.todos().forEach(a -> linhas.add(linha(TipoDeConteudo.ANTECEDENTE, a.codigo(), a.nome(), a)));
        Magias.todas().forEach(m -> linhas.add(linha(TipoDeConteudo.MAGIA, m.codigo(), m.nome(), m)));
        Monstros.todos().forEach(m -> linhas.add(linha(TipoDeConteudo.MONSTRO, m.codigo(), m.nome(), m)));
        Equipamentos.todos().forEach(i -> linhas.add(linha(TipoDeConteudo.ITEM, i.codigo(), i.nome(), i)));
        doArquivo(TipoDeConteudo.ITEM, "armas", Item.class).forEach(linhas::add);
        Armaduras.todas().forEach(a -> linhas.add(new Linha(TipoDeConteudo.ITEM, a.codigo(), a.nome(), dadosDa(a))));
        return linhas;
    }

    /** Passa cada entrada pela classe das regras, que recusa o que não faz sentido. */
    private <T> List<Linha> doArquivo(TipoDeConteudo tipo, String arquivo, Class<T> classe) {
        return ArquivoDoSrd.ler(json, arquivo).stream()
                .map(e -> linha(tipo, e.codigo(), e.nome(),
                        conversor.paraRegra(e.codigo(), e.nome(), e.dados(), classe)))
                .toList();
    }

    private Linha linha(TipoDeConteudo tipo, String codigo, String nome, Object regra) {
        Map<String, Object> dados = conversor.paraDados(regra);
        dados.replaceAll((campo, valor) -> emOrdem(valor));
        return new Linha(tipo, codigo, nome, dados);
    }

    /** Os conjuntos (perícias, classes...) saem do Java em ordem sorteada; em ordem, só grava quando mudou mesmo. */
    private static Object emOrdem(Object valor) {
        return valor instanceof List<?> lista && lista.stream().allMatch(String.class::isInstance)
                ? lista.stream().sorted().toList() : valor;
    }

    /** A armadura é um item como os outros, com os números dela à parte. */
    private Map<String, Object> dadosDa(Armadura armadura) {
        Map<String, Object> daArmadura = conversor.paraDados(armadura);
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("categoria", CategoriaDeItem.ARMADURA.name());
        dados.put("pesoEmLibras", daArmadura.remove("peso"));
        dados.put("preco", null);
        dados.put("armadura", daArmadura);
        return dados;
    }
}
