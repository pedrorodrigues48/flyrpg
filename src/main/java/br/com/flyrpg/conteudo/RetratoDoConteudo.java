package br.com.flyrpg.conteudo;

import br.com.flyrpg.regras.dnd5e.Efeito;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** O que o mestre leu quando aprovou. */
public record RetratoDoConteudo(String nome, String fonte, Map<String, Object> dados, List<Efeito> efeitos) {

    static RetratoDoConteudo de(Conteudo c) {
        return new RetratoDoConteudo(c.getNome(), c.getFonte(), c.getDados(), c.getEfeitos());
    }

    /** Tudo num mapa só, para comparar campo a campo. */
    Map<String, Object> campos() {
        Map<String, Object> campos = new LinkedHashMap<>();
        campos.put("nome", nome);
        campos.put("fonte", fonte);
        campos.putAll(dados);
        campos.put("efeitos", efeitos.stream().map(e -> {
            Map<String, Object> efeito = new LinkedHashMap<>();
            efeito.put("nome", e.tipo().name() + (e.alvo() == null ? "" : " " + e.alvo()));
            efeito.put("valor", e.valor() == null ? "sim" : e.valor());
            return efeito;
        }).toList());
        return campos;
    }
}
