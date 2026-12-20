package br.com.flyrpg.regras.dnd5e;

import java.util.Set;

/**
 * Um personagem de nível 1 que passou por todas as regras da criação.
 *
 * @param atributos    os valores finais, já com os bônus de raça
 * @param pericias     todas as perícias com proficiência (raça + antecedente + classe)
 * @param pvBase       soma dos dados de vida, sem CON (no nível 1: o dado de vida cheio)
 */
public record PersonagemCriado(String nome, Raca raca, Classe classe, Antecedente antecedente,
                               int nivel, Atributos atributos,
                               Set<Pericia> pericias, Set<Atributo> salvaguardas,
                               int pvBase) {

    public PersonagemCriado {
        pericias = Set.copyOf(pericias);
        salvaguardas = Set.copyOf(salvaguardas);
    }
}
