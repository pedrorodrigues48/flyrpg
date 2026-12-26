package br.com.flyrpg.op;

import br.com.flyrpg.conteudo.Conteudo;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.regras.op.ArmaDoAgente;
import br.com.flyrpg.regras.op.ItemDoAgente;
import br.com.flyrpg.regras.op.OrigemDoAgente;
import br.com.flyrpg.regras.op.Poder;
import br.com.flyrpg.regras.op.Ritual;
import br.com.flyrpg.regras.op.Trilha;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

/** O que já vem no FlyRPG junto do que alguém criou. */
final class LivroComProprios implements LivroDoPortal {

    private static final LivroDoPortal PRONTO = CatalogoPronto.UNICO;

    private final Map<String, OrigemDoAgente> origens = new LinkedHashMap<>();
    private final Map<String, Poder> poderes = new LinkedHashMap<>();
    private final Map<String, Trilha> trilhas = new LinkedHashMap<>();
    private final Map<String, Ritual> rituais = new LinkedHashMap<>();
    private final Map<String, ArmaDoAgente> armas = new LinkedHashMap<>();
    private final Map<String, ItemDoAgente> itens = new LinkedHashMap<>();
    /** O que a ficha já usa e a pessoa não vê mais: vale quando alguém pergunta pelo código, mas não se escolhe. */
    private final LivroComProprios jaUsa;

    LivroComProprios(List<Conteudo> proprios, LivroComProprios jaUsa, ConteudoService conteudos) {
        this.jaUsa = jaUsa;
        for (Conteudo c : proprios) {
            String codigo = c.getCodigo();
            switch (c.getTipo()) {
                case ORIGEM -> origens.put(codigo, conteudos.paraRegra(c, OrigemDoAgente.class));
                case PODER -> poderes.put(codigo, conteudos.paraRegra(c, Poder.class));
                case TRILHA -> trilhas.put(codigo, conteudos.paraRegra(c, Trilha.class));
                case RITUAL -> rituais.put(codigo, conteudos.paraRegra(c, Ritual.class));
                case ARMA -> armas.put(codigo, conteudos.paraRegra(c, ArmaDoAgente.class));
                case EQUIPAMENTO -> itens.put(codigo, conteudos.paraRegra(c, ItemDoAgente.class));
                default -> {
                    // As ameaças não são de ficha nenhuma
                }
            }
        }
    }

    private static <T> Collection<T> juntar(Map<String, T> proprios, Collection<T> prontos) {
        return Stream.concat(proprios.values().stream(), prontos.stream()).toList();
    }

    @Override
    public Collection<OrigemDoAgente> origens() {
        return juntar(origens, PRONTO.origens());
    }

    @Override
    public Collection<Poder> poderes() {
        return juntar(poderes, PRONTO.poderes());
    }

    @Override
    public Collection<Trilha> trilhas() {
        return juntar(trilhas, PRONTO.trilhas());
    }

    @Override
    public Collection<Ritual> rituais() {
        return juntar(rituais, PRONTO.rituais());
    }

    @Override
    public Collection<ArmaDoAgente> armas() {
        return juntar(armas, PRONTO.armas());
    }

    @Override
    public Collection<ItemDoAgente> itens() {
        return juntar(itens, PRONTO.itens());
    }

    @Override
    public Optional<OrigemDoAgente> origem(String codigo) {
        return Optional.ofNullable(origens.get(codigo)).or(() -> jaUsa == null ? PRONTO.origem(codigo) : jaUsa.origem(codigo));
    }

    @Override
    public Optional<Poder> poder(String codigo) {
        return Optional.ofNullable(poderes.get(codigo)).or(() -> jaUsa == null ? PRONTO.poder(codigo) : jaUsa.poder(codigo));
    }

    @Override
    public Optional<Trilha> trilha(String codigo) {
        return Optional.ofNullable(trilhas.get(codigo)).or(() -> jaUsa == null ? PRONTO.trilha(codigo) : jaUsa.trilha(codigo));
    }

    @Override
    public Optional<Ritual> ritual(String codigo) {
        return Optional.ofNullable(rituais.get(codigo)).or(() -> jaUsa == null ? PRONTO.ritual(codigo) : jaUsa.ritual(codigo));
    }

    @Override
    public Optional<ArmaDoAgente> arma(String codigo) {
        return Optional.ofNullable(armas.get(codigo)).or(() -> jaUsa == null ? PRONTO.arma(codigo) : jaUsa.arma(codigo));
    }

    @Override
    public Optional<ItemDoAgente> item(String codigo) {
        return Optional.ofNullable(itens.get(codigo)).or(() -> jaUsa == null ? PRONTO.item(codigo) : jaUsa.item(codigo));
    }
}
