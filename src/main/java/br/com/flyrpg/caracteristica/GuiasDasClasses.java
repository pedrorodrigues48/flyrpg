package br.com.flyrpg.caracteristica;

import br.com.flyrpg.conteudo.ArquivoDoSrd;
import br.com.flyrpg.conteudo.ConversorDeDados;
import br.com.flyrpg.regras.dnd5e.GuiaDaClasse;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

/** As características das 12 classes, lidas uma vez quando a API sobe. */
@Component
public class GuiasDasClasses {

    private final Map<String, GuiaDaClasse> guias;

    public GuiasDasClasses(JsonMapper json, ConversorDeDados conversor) {
        this.guias = ArquivoDoSrd.ler(json, "classes").stream().collect(Collectors.toUnmodifiableMap(
                ArquivoDoSrd.Entrada::codigo,
                e -> conversor.paraRegra(e.codigo(), e.nome(), e.dados(), GuiaDaClasse.class)));
    }

    public GuiaDaClasse da(String classe) {
        GuiaDaClasse guia = guias.get(classe);
        if (guia == null) {
            throw new IllegalStateException("Classe sem características no catálogo: " + classe);
        }
        return guia;
    }
}
