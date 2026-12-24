package br.com.flyrpg.conteudo;

import br.com.flyrpg.regras.dnd5e.Efeito;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

/**
 * Um catálogo de resources/srd, gerado por scripts/srd (os números vêm da fonte; os textos, da tradução).
 */
public final class ArquivoDoSrd {

    private static final TypeReference<List<Entrada>> ENTRADAS = new TypeReference<>() {
    };

    /**
     * @param original o nome na fonte em inglês ("index"), para os testes conferirem um com o outro
     * @param efeitos  o que muda na ficha; vazio em quase tudo
     */
    public record Entrada(String codigo, String nome, String original, Map<String, Object> dados,
                          List<Efeito> efeitos) {

        public Entrada {
            efeitos = efeitos == null ? List.of() : List.copyOf(efeitos);
        }
    }

    private ArquivoDoSrd() {
    }

    public static List<Entrada> ler(JsonMapper json, String nome) {
        try (InputStream arquivo = ArquivoDoSrd.class.getResourceAsStream("/srd/" + nome + ".json")) {
            if (arquivo == null) {
                throw new IllegalStateException("Falta o catálogo do SRD: srd/" + nome + ".json");
            }
            return json.readValue(arquivo, ENTRADAS);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
