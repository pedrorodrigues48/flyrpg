package br.com.flyrpg.regras.dnd5e;

import java.util.List;
import java.util.Set;

/**
 * O que o jogador escolheu no passo a passo da criação.
 *
 * @param atributosBase              os valores antes dos bônus de raça
 * @param valoresRolados             só no método ROLAGEM: os seis números que o servidor rolou
 * @param periciasDaClasse           as perícias escolhidas da lista da classe
 * @param periciasDaRaca             só pra raças que deixam escolher (Meio-Elfo)
 * @param atributosEscolhidosDaRaca  só pra raças que deixam escolher +1 (Meio-Elfo)
 */
public record PedidoDeCriacao(String nome, String raca, String classe, String antecedente,
                              MetodoDeAtributos metodo, Atributos atributosBase,
                              List<Integer> valoresRolados,
                              Set<Pericia> periciasDaClasse,
                              Set<Pericia> periciasDaRaca,
                              Set<Atributo> atributosEscolhidosDaRaca) {

    public PedidoDeCriacao {
        valoresRolados = valoresRolados == null ? List.of() : List.copyOf(valoresRolados);
        periciasDaClasse = periciasDaClasse == null ? Set.of() : Set.copyOf(periciasDaClasse);
        periciasDaRaca = periciasDaRaca == null ? Set.of() : Set.copyOf(periciasDaRaca);
        atributosEscolhidosDaRaca = atributosEscolhidosDaRaca == null
                ? Set.of() : Set.copyOf(atributosEscolhidosDaRaca);
    }
}
