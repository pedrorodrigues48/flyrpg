package br.com.flyrpg.regras.dnd5e;

import java.util.Set;

/**
 * As magias que vêm das características, e não das que o personagem escolheu.
 *
 * @param sempre    estão sempre preparadas, sem contar no limite
 * @param semEspaco dá para conjurar sem gastar espaço
 * @param naLista   entram na lista da classe, para escolher
 * @param ocupadas  quantas do limite já foram usadas por elas (Segredos Mágicos)
 */
public record MagiasConcedidas(Set<String> sempre, Set<String> semEspaco, Set<String> naLista, int ocupadas) {

    public static final MagiasConcedidas NENHUMA = new MagiasConcedidas(Set.of(), Set.of(), Set.of(), 0);

    public MagiasConcedidas {
        sempre = Set.copyOf(sempre);
        semEspaco = Set.copyOf(semEspaco);
        naLista = Set.copyOf(naLista);
    }
}
