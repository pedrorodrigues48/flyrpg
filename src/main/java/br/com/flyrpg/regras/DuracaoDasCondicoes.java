package br.com.flyrpg.regras;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Quantas rodadas faltam para cada condição de alguém no combate. A conta desce no fim do turno de quem tem a condição.
 * Condição que não está aqui dura até alguém tirar. Cada uma vai pelo código, que é de cada sistema.
 */
public record DuracaoDasCondicoes(Map<String, Integer> rodadas) {

    public static final int MAXIMO = 100;
    public static final DuracaoDasCondicoes NENHUMA = new DuracaoDasCondicoes(Map.of());

    /** @param acabaram as que chegaram a zero, em ordem alfabética */
    public record FimDoTurno(DuracaoDasCondicoes restam, List<String> acabaram) {
    }

    public DuracaoDasCondicoes {
        rodadas = Map.copyOf(rodadas);
    }

    /** @param quantas null para durar até alguém tirar */
    public DuracaoDasCondicoes com(String condicao, Integer quantas) {
        if (quantas != null && (quantas < 1 || quantas > MAXIMO)) {
            throw new RegraVioladaException(List.of("A duração vai de 1 a " + MAXIMO + " rodadas"));
        }
        Map<String, Integer> novas = copia();
        if (quantas == null) {
            novas.remove(condicao);
        } else {
            novas.put(condicao, quantas);
        }
        return new DuracaoDasCondicoes(novas);
    }

    /** Esquece as de condições que já saíram por outro caminho (o jogador tirou na ficha, por exemplo). */
    public DuracaoDasCondicoes soDe(Set<String> presentes) {
        Map<String, Integer> novas = copia();
        novas.keySet().retainAll(presentes);
        return new DuracaoDasCondicoes(novas);
    }

    public FimDoTurno fimDoTurno() {
        Map<String, Integer> restam = copia();
        restam.replaceAll((condicao, quantas) -> quantas - 1);
        Set<String> acabaram = new TreeSet<>();
        restam.forEach((condicao, quantas) -> {
            if (quantas <= 0) {
                acabaram.add(condicao);
            }
        });
        restam.keySet().removeAll(acabaram);
        return new FimDoTurno(new DuracaoDasCondicoes(restam), List.copyOf(acabaram));
    }

    private Map<String, Integer> copia() {
        return new TreeMap<>(rodadas);
    }
}
