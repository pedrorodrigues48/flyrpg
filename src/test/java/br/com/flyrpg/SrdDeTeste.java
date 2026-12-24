package br.com.flyrpg;

import br.com.flyrpg.conteudo.ArquivoDoSrd;
import br.com.flyrpg.conteudo.ConversorDeDados;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** O catálogo do SRD e a fonte em inglês, para os testes sem Spring compararem um com o outro. */
public final class SrdDeTeste {

    private static final JsonMapper JSON = JsonMapper.builder().build();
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
