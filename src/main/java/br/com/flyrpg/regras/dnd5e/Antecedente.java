package br.com.flyrpg.regras.dnd5e;

import java.util.Set;

/** O passado do personagem. Dá perícias fixas. */
public record Antecedente(String codigo, String nome, Set<Pericia> pericias) {

    public Antecedente {
        pericias = Set.copyOf(pericias);
    }
}
