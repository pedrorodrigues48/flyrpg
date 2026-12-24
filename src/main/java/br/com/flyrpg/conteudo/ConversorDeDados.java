package br.com.flyrpg.conteudo;

import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.json.JsonMapper;

/** Leva os "dados" (JSON) para as classes das regras e traz de volta. */
@Component
public class ConversorDeDados {

    private static final TypeReference<LinkedHashMap<String, Object>> MAPA = new TypeReference<>() {
    };

    private final JsonMapper json;

    public ConversorDeDados(JsonMapper json) {
        this.json = json;
    }

    /** Sem o código e o nome: esses têm coluna própria. */
    public Map<String, Object> paraDados(Object regra) {
        Map<String, Object> dados = json.convertValue(regra, MAPA);
        dados.remove("codigo");
        dados.remove("nome");
        return dados;
    }

    public <T> T paraRegra(String codigo, String nome, Map<String, Object> dados, Class<T> classe) {
        Map<String, Object> completo = new LinkedHashMap<>(dados);
        completo.put("codigo", codigo);
        completo.put("nome", nome);
        try {
            return json.convertValue(completo, classe);
        } catch (JacksonException e) {
            throw new RegraVioladaException(List.of(motivo(e)));
        }
    }

    /** As regras explicam o erro em português; um tipo trocado (texto no lugar de número), o Jackson explica mal. */
    public static String motivo(JacksonException erro) {
        for (Throwable causa = erro; causa != null; causa = causa.getCause()) {
            if (causa instanceof IllegalArgumentException && !(causa instanceof JacksonException)
                    && causa.getMessage() != null) {
                return causa.getMessage();
            }
        }
        if (erro instanceof InvalidFormatException formato && formato.getTargetType() != null && formato.getTargetType().isEnum()) {
            return "O campo \"" + (formato.getPath().isEmpty() ? "?" : formato.getPath().getLast().getPropertyName())
                    + "\" não aceita \"" + formato.getValue() + "\". Use um destes: "
                    + Arrays.stream(formato.getTargetType().getEnumConstants()).map(e -> ((Enum<?>) e).name())
                            .collect(Collectors.joining(", "));
        }
        String campo = erro instanceof tools.jackson.databind.DatabindException onde && !onde.getPath().isEmpty()
                ? onde.getPath().getLast().getPropertyName() : null;
        return campo == null ? "Um dos campos está num formato inválido" : "O campo \"" + campo + "\" está num formato inválido";
    }
}
