package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.dnd5e.srd.Classes;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * O que um item tem de mágico.
 *
 * @param sintonia       quem pode se sintonizar; null se o item funciona sem sintonia
 * @param base           a arma ou armadura comum de que ele é feito, quando só pode ser uma (o código)
 * @param bases          as armas ou armaduras entre as quais se escolhe, ex.: qualquer espada
 * @param variantes      as versões de uma família (o Cinto de Força de Gigante tem seis): só elas entram no inventário
 * @param semPenalidades o mitral tira a FOR mínima e a desvantagem em Furtividade da armadura
 */
public record ItemMagico(Tipo tipo, Raridade raridade, Sintonia sintonia, String base, List<String> bases,
                         List<String> variantes, boolean semPenalidades) {

    public enum Tipo { ARMA, ARMADURA, MUNICAO, MARAVILHOSO, POCAO, ANEL, BASTAO, PERGAMINHO, CAJADO, VARINHA }

    /** VARIA é da família de itens em que cada versão tem a sua raridade. */
    public enum Raridade { COMUM, INCOMUM, RARO, MUITO_RARO, LENDARIO, ARTEFATO, VARIA }

    /**
     * Quem pode se sintonizar.
     *
     * @param quem    como mostrar, ex.: "por um mago"; null se qualquer um pode
     * @param classes uma destas classes; vazia se qualquer classe serve
     * @param raca    o começo do código da raça, ex.: "anao"
     */
    public record Sintonia(String quem, List<String> classes, String raca) {

        public Sintonia {
            classes = classes == null ? List.of() : List.copyOf(classes);
            if (quem == null && !classes.isEmpty()) {
                quem = "por " + classes.stream().map(c -> Classes.porCodigo(c).map(Classe::nome).orElse(c).toLowerCase())
                        .collect(Collectors.joining(" ou "));
            }
        }

        /** O alinhamento e a hora do dia não estão na ficha: esses o jogador confere. */
        public boolean serve(Set<String> classesDoPersonagem, String racaDoPersonagem) {
            return (classes.isEmpty() || classes.stream().anyMatch(classesDoPersonagem::contains))
                    && (raca == null || racaDoPersonagem.startsWith(raca));
        }
    }

    public ItemMagico {
        bases = bases == null ? List.of() : List.copyOf(bases);
        variantes = variantes == null ? List.of() : List.copyOf(variantes);
        if (raridade == null) {
            throw new IllegalArgumentException("Escolha a raridade do item mágico");
        }
    }

    ItemMagico feitoDe(String codigoDaBase) {
        return new ItemMagico(tipo, raridade, sintonia, codigoDaBase, List.of(), List.of(), semPenalidades);
    }
}
