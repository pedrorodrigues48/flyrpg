package br.com.flyrpg.regras.dnd5e;

import java.util.Set;

/**
 * Uma classe do 5e, com o que importa na criação.
 *
 * @param dadoDeVida        faces do dado de vida (Guerreiro: 10)
 * @param salvaguardas      os dois atributos de salvaguarda com proficiência
 * @param periciasAEscolher quantas perícias o jogador escolhe da lista
 * @param opcoesDePericia   a lista de onde ele escolhe
 */
public record Classe(String codigo, String nome, int dadoDeVida,
                     Set<Atributo> salvaguardas,
                     int periciasAEscolher, Set<Pericia> opcoesDePericia) {

    public Classe {
        salvaguardas = Set.copyOf(salvaguardas);
        opcoesDePericia = Set.copyOf(opcoesDePericia);
    }
}
