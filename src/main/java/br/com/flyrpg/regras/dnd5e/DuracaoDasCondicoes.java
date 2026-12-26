package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Quantas rodadas faltam para cada condição de alguém no combate. A conta desce no fim do turno de quem tem a condição.
 * Condição que não está aqui dura até alguém tirar.
 */
public record DuracaoDasCondicoes(Map<Condicao, Integer> rodadas) {

    public static final int MAXIMO = 100;
    public static final DuracaoDasCondicoes NENHUMA = new DuracaoDasCondicoes(Map.of());

    /** @param acabaram as que chegaram a zero, na ordem do livro */
    public record FimDoTurno(DuracaoDasCondicoes restam, List<Condicao> acabaram) {
    }

    public DuracaoDasCondicoes {
        rodadas = Map.copyOf(rodadas);
    }

    /** @param quantas null para durar até alguém tirar */
    public DuracaoDasCondicoes com(Condicao condicao, Integer quantas) {
        if (quantas != null && (quantas < 1 || quantas > MAXIMO)) {
            throw new RegraVioladaException(List.of("A duração vai de 1 a " + MAXIMO + " rodadas"));
        }
        Map<Condicao, Integer> novas = copia();
        if (quantas == null) {
            novas.remove(condicao);
        } else {
            novas.put(condicao, quantas);
        }
        return new DuracaoDasCondicoes(novas);
    }

    /** Esquece as de condições que já saíram por outro caminho (o jogador tirou na ficha, por exemplo). */
    public DuracaoDasCondicoes soDe(Set<Condicao> presentes) {
        Map<Condicao, Integer> novas = copia();
        novas.keySet().retainAll(presentes);
        return new DuracaoDasCondicoes(novas);
    }

    public FimDoTurno fimDoTurno() {
        Map<Condicao, Integer> restam = copia();
        restam.replaceAll((condicao, quantas) -> quantas - 1);
        Set<Condicao> acabaram = EnumSet.noneOf(Condicao.class);
        restam.forEach((condicao, quantas) -> {
            if (quantas <= 0) {
                acabaram.add(condicao);
            }
        });
        restam.keySet().removeAll(acabaram);
        return new FimDoTurno(new DuracaoDasCondicoes(restam), List.copyOf(acabaram));
    }

    private Map<Condicao, Integer> copia() {
        Map<Condicao, Integer> copia = new EnumMap<>(Condicao.class);
        copia.putAll(rodadas);
        return copia;
    }
}
