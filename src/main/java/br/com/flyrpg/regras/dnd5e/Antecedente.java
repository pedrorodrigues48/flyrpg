package br.com.flyrpg.regras.dnd5e;

import java.util.Set;

/** O passado do personagem. Dá perícias fixas, e às vezes idiomas ou ferramentas. */
public record Antecedente(String codigo, String nome, Set<Pericia> pericias, Saberes saberes) {

    public Antecedente {
        pericias = Set.copyOf(pericias);
        saberes = saberes == null ? Saberes.NENHUM : saberes;
    }
}
