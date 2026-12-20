package br.com.flyrpg.regras.dnd5e;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Regra: quando há valores pra distribuir (padrão ou rolados),
 * cada valor é usado exatamente uma vez.
 */
public final class Distribuicao {

    private Distribuicao() {
    }

    /** Devolve um erro se os atributos não forem exatamente os valores disponíveis. */
    public static Optional<String> conferir(List<Integer> disponiveis, Atributos escolhidos) {
        List<Integer> usados = new ArrayList<>();
        for (Atributo atributo : Atributo.values()) {
            usados.add(escolhidos.valor(atributo));
        }
        if (ordenado(usados).equals(ordenado(disponiveis))) {
            return Optional.empty();
        }
        return Optional.of("Os atributos " + usados + " não usam cada valor de "
                + disponiveis + " exatamente uma vez");
    }

    private static List<Integer> ordenado(List<Integer> valores) {
        return valores.stream().sorted().toList();
    }
}
