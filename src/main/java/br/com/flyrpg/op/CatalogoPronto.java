package br.com.flyrpg.op;

import br.com.flyrpg.regras.op.ArmaDoAgente;
import br.com.flyrpg.regras.op.Classe;
import br.com.flyrpg.regras.op.Condicao;
import br.com.flyrpg.regras.op.ItemDoAgente;
import br.com.flyrpg.regras.op.Nex;
import br.com.flyrpg.regras.op.OrigemDoAgente;
import br.com.flyrpg.regras.op.Poder;
import br.com.flyrpg.regras.op.Ritual;
import br.com.flyrpg.regras.op.Trilha;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.json.JsonMapper;

/**
 * O que já vem no FlyRPG, lido uma vez dos arquivos em resources/op: contas públicas, textos do livro básico
 * (scripts/op) e, no que não é Conteúdo Open Game, resumos escritos aqui.
 */
public final class CatalogoPronto implements LivroDoPortal {

    private static final JsonMapper JSON = JsonMapper.builder()
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES).build();

    public static final CatalogoPronto UNICO = new CatalogoPronto();

    private final Map<String, OrigemDoAgente> origens = ler("origens", OrigemDoAgente[].class, OrigemDoAgente::codigo);
    private final Map<String, Poder> poderes = ler("poderes", Poder[].class, Poder::codigo);
    private final Map<String, Trilha> trilhas = ler("trilhas", Trilha[].class, Trilha::codigo);
    private final Map<String, Ritual> rituais = ler("rituais", Ritual[].class, Ritual::codigo);
    private final Map<String, ArmaDoAgente> armas = ler("armas", ArmaDoAgente[].class, ArmaDoAgente::codigo);
    private final Map<String, ItemDoAgente> itens = ler("itens", ItemDoAgente[].class, ItemDoAgente::codigo);

    private final Map<Condicao, TextoDaCondicao> condicoes = ler("condicoes", TextoDaCondicao[].class, TextoDaCondicao::codigo);
    private final Map<Classe, TextoDaClasse> classes = ler("classes", TextoDaClasse[].class, TextoDaClasse::codigo);

    /** Só os textos: o que a condição muda está em Condicao. O nome é como o script acha o texto na fonte. */
    private record TextoDaCondicao(Condicao codigo, String nome, String descricao) {
    }

    private record TextoDaClasse(Classe codigo, String nome, String resumo, String descricao, TextoDaHabilidade habilidade) {
    }

    private record TextoDaHabilidade(String nome, String descricao) {
    }

    private CatalogoPronto() {
    }

    private static <K, T> Map<K, T> ler(String arquivo, Class<T[]> tipo, Function<T, K> codigo) {
        try (InputStream entrada = CatalogoPronto.class.getResourceAsStream("/op/" + arquivo + ".json")) {
            Map<K, T> mapa = new LinkedHashMap<>();
            for (T um : JSON.readValue(entrada, tipo)) {
                if (mapa.put(codigo.apply(um), um) != null) {
                    throw new IllegalStateException("Código repetido em " + arquivo + ": " + codigo.apply(um));
                }
            }
            return mapa;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public String descricao(Condicao condicao) {
        return condicoes.get(condicao).descricao();
    }

    public String descricao(Classe classe) {
        return classes.get(classe).descricao();
    }

    /** A frase curta que vem antes do texto do livro; nula quando a descrição já é curta. */
    public String resumo(Classe classe) {
        return classes.get(classe).resumo();
    }

    /** O do ocultista é nosso e traz o círculo deste passo. */
    public String descricaoDaHabilidade(Classe classe, int passo) {
        return classe == Classe.OCULTISTA ? "Você aprende e conjura rituais até o " + Nex.circuloMaximo(passo) + "º círculo."
                : classes.get(classe).habilidade().descricao();
    }

    @Override
    public Collection<OrigemDoAgente> origens() {
        return List.copyOf(origens.values());
    }

    @Override
    public Collection<Poder> poderes() {
        return List.copyOf(poderes.values());
    }

    @Override
    public Collection<Trilha> trilhas() {
        return List.copyOf(trilhas.values());
    }

    @Override
    public Collection<Ritual> rituais() {
        return List.copyOf(rituais.values());
    }

    @Override
    public Collection<ArmaDoAgente> armas() {
        return List.copyOf(armas.values());
    }

    @Override
    public Collection<ItemDoAgente> itens() {
        return List.copyOf(itens.values());
    }

    @Override
    public Optional<OrigemDoAgente> origem(String codigo) {
        return Optional.ofNullable(origens.get(codigo));
    }

    @Override
    public Optional<Poder> poder(String codigo) {
        return Optional.ofNullable(poderes.get(codigo));
    }

    @Override
    public Optional<Trilha> trilha(String codigo) {
        return Optional.ofNullable(trilhas.get(codigo));
    }

    @Override
    public Optional<Ritual> ritual(String codigo) {
        return Optional.ofNullable(rituais.get(codigo));
    }

    @Override
    public Optional<ArmaDoAgente> arma(String codigo) {
        return Optional.ofNullable(armas.get(codigo));
    }

    @Override
    public Optional<ItemDoAgente> item(String codigo) {
        return Optional.ofNullable(itens.get(codigo));
    }
}
