package br.com.flyrpg;

import br.com.flyrpg.conteudo.ArquivoDoSrd;
import br.com.flyrpg.conteudo.ConversorDeDados;
import br.com.flyrpg.regras.dnd5e.GuiaDaClasse;
import br.com.flyrpg.regras.dnd5e.Magia;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** O catálogo do SRD e a fonte em inglês, para os testes sem Spring compararem um com o outro. */
public final class SrdDeTeste {

    /** Como no application.yaml: campo que falta fica com o padrão do Java. */
    private static final JsonMapper JSON = JsonMapper.builder()
            .disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES).build();
    private static final ConversorDeDados CONVERSOR = new ConversorDeDados(JSON);

    private SrdDeTeste() {
    }

    /** Um arquivo do 5e-database: fonte("Spells"), com cada entrada pelo "index". */
    public static Map<String, JsonNode> fonte(String nome) {
        try (InputStream arquivo = SrdDeTeste.class.getResourceAsStream("/srd-fonte/5e-SRD-" + nome + ".json")) {
            return StreamSupport.stream(JSON.readTree(arquivo).spliterator(), false)
                    .collect(Collectors.toMap(n -> n.get("index").asString(), n -> n));
        } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
        }
    }

    public static List<ArquivoDoSrd.Entrada> catalogo(String nome) {
        return ArquivoDoSrd.ler(JSON, nome);
    }

    /** Para montar um Conjurador sem banco: new Conjurador(SrdDeTeste::magia). */
    public static Optional<Magia> magia(String codigo) {
        return Optional.ofNullable(Magias.TODAS.get(codigo));
    }

    /** As características de cada classe, pelo código dela. */
    public static Map<String, GuiaDaClasse> guias() {
        return Guias.TODOS;
    }

    private static final class Guias {
        static final Map<String, GuiaDaClasse> TODOS = catalogo("classes").stream()
                .collect(Collectors.toMap(ArquivoDoSrd.Entrada::codigo, e -> regra(e, GuiaDaClasse.class)));
    }

    /** Só lê o arquivo quando algum teste pede uma magia. */
    private static final class Magias {
        static final Map<String, Magia> TODAS = catalogo("magias").stream()
                .collect(Collectors.toMap(ArquivoDoSrd.Entrada::codigo, e -> regra(e, Magia.class)));
    }

    /** Uma entrada do catálogo já na classe das regras: regra("armas", "espada-longa", Item.class). */
    public static <T> T regra(String catalogo, String codigo, Class<T> classe) {
        return catalogo(catalogo).stream().filter(e -> e.codigo().equals(codigo)).findFirst()
                .map(e -> regra(e, classe))
                .orElseThrow(() -> new AssertionError("Não está no catálogo: " + codigo));
    }

    public static <T> T regra(ArquivoDoSrd.Entrada entrada, Class<T> classe) {
        return CONVERSOR.paraRegra(entrada.codigo(), entrada.nome(), entrada.dados(), classe);
    }
}
