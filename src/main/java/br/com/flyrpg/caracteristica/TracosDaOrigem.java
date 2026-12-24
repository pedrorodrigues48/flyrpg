package br.com.flyrpg.caracteristica;

import br.com.flyrpg.conteudo.ArquivoDoSrd;
import br.com.flyrpg.conteudo.ConversorDeDados;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** O texto dos traços das raças do SRD e do Acólito. É só para ler: os números já estão em Racas e Antecedentes. */
@Component
public class TracosDaOrigem {

    public record Traco(String nome, String descricao) {
    }

    private record Origem(String codigo, List<Traco> tracos) {
    }

    private final Map<String, List<Traco>> porOrigem;

    public TracosDaOrigem(JsonMapper json, ConversorDeDados conversor) {
        this.porOrigem = ArquivoDoSrd.ler(json, "tracos").stream().collect(Collectors.toUnmodifiableMap(
                ArquivoDoSrd.Entrada::codigo,
                e -> conversor.paraRegra(e.codigo(), e.nome(), e.dados(), Origem.class).tracos()));
    }

    /** Vazio no que alguém criou: esse já vem com o próprio texto. */
    public List<Traco> de(String racaOuAntecedente) {
        return porOrigem.getOrDefault(racaOuAntecedente, List.of());
    }
}
