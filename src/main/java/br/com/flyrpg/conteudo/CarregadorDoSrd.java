package br.com.flyrpg.conteudo;

import br.com.flyrpg.regras.dnd5e.Efeito;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.Magia;
import br.com.flyrpg.regras.dnd5e.Monstro;
import br.com.flyrpg.regras.dnd5e.Subclasse;
import br.com.flyrpg.regras.dnd5e.Talento;
import br.com.flyrpg.regras.dnd5e.srd.Antecedentes;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Racas;
import jakarta.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/**
 * Copia o catálogo do SRD para a tabela conteudo, toda vez que a API sobe. Raças, classes e antecedentes
 * moram no código; o que é grande (itens, magias, monstros) vem dos arquivos de resources/srd.
 * Só grava o que é novo ou mudou. Não encosta no que as pessoas criaram.
 */
@Component
public class CarregadorDoSrd {

    public static final String FONTE = "SRD 5.1";

    private record Linha(TipoDeConteudo tipo, String codigo, String nome, Map<String, Object> dados,
                         List<Efeito> efeitos) {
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
                .map(l -> new Object[] {l.tipo().name(), l.codigo(), l.nome(), FONTE, json.writeValueAsString(l.dados()),
                        json.writeValueAsString(l.efeitos())})
                .toList();
        banco.batchUpdate("""
                insert into conteudo (tipo, codigo, nome, origem, fonte, dados, efeitos)
                values (?, ?, ?, 'SRD', ?, ?::jsonb, ?::jsonb)
                on conflict (sistema, tipo, codigo) do update
                   set nome = excluded.nome, fonte = excluded.fonte, dados = excluded.dados,
                       efeitos = excluded.efeitos, atualizado_em = now()
                 where conteudo.origem = 'SRD'
                   and (conteudo.nome, conteudo.fonte, conteudo.dados, conteudo.efeitos)
                       is distinct from (excluded.nome, excluded.fonte, excluded.dados, excluded.efeitos)
                """, valores);
    }

    private List<Linha> linhas() {
        List<Linha> linhas = new ArrayList<>();
        Racas.todas().forEach(r -> linhas.add(linha(TipoDeConteudo.RACA, r.codigo(), r.nome(), r)));
        Classes.todas().forEach(c -> linhas.add(linha(TipoDeConteudo.CLASSE, c.codigo(), c.nome(), c)));
        Antecedentes.todos().forEach(a -> linhas.add(linha(TipoDeConteudo.ANTECEDENTE, a.codigo(), a.nome(), a)));
        doArquivo(TipoDeConteudo.MAGIA, "magias", Magia.class).forEach(linhas::add);
        doArquivo(TipoDeConteudo.MONSTRO, "monstros", Monstro.class).forEach(linhas::add);
        doArquivo(TipoDeConteudo.ITEM, "armas", Item.class).forEach(linhas::add);
        doArquivo(TipoDeConteudo.ITEM, "equipamentos", Item.class).forEach(linhas::add);
        doArquivo(TipoDeConteudo.ITEM, "itens-magicos", Item.class).forEach(linhas::add);
        doArquivo(TipoDeConteudo.SUBCLASSE, "subclasses", Subclasse.class).forEach(linhas::add);
        doArquivo(TipoDeConteudo.TALENTO, "talentos", Talento.class).forEach(linhas::add);
        return linhas;
    }

    /** Passa cada entrada pela classe das regras, que recusa o que não faz sentido. */
    private <T> List<Linha> doArquivo(TipoDeConteudo tipo, String arquivo, Class<T> classe) {
        return ArquivoDoSrd.ler(json, arquivo).stream()
                .map(e -> linha(tipo, e.codigo(), e.nome(),
                        conversor.paraRegra(e.codigo(), e.nome(), e.dados(), classe), e.efeitos()))
                .toList();
    }

    private Linha linha(TipoDeConteudo tipo, String codigo, String nome, Object regra) {
        return linha(tipo, codigo, nome, regra, List.of());
    }

    private Linha linha(TipoDeConteudo tipo, String codigo, String nome, Object regra, List<Efeito> efeitos) {
        Map<String, Object> dados = conversor.paraDados(regra);
        dados.replaceAll((campo, valor) -> emOrdem(valor));
        return new Linha(tipo, codigo, nome, dados, efeitos);
    }

    /** Os conjuntos (perícias, classes...) saem do Java em ordem sorteada; em ordem, só grava quando mudou mesmo. */
    private static Object emOrdem(Object valor) {
        return valor instanceof List<?> lista && lista.stream().allMatch(String.class::isInstance)
                ? lista.stream().sorted().toList() : valor;
    }
}
