package br.com.flyrpg.regras.dnd5e;

import java.util.List;

/**
 * As características de uma classe do SRD, com o texto e o que cada uma faz.
 *
 * @param nomeDaSubclasse como a classe chama a subclasse: "Caminho Primitivo"
 */
public record GuiaDaClasse(String codigo, String nome, String nomeDaSubclasse, int subclasseNoNivel,
                           List<Caracteristica> caracteristicas) {

    public GuiaDaClasse {
        caracteristicas = List.copyOf(caracteristicas);
    }
}
