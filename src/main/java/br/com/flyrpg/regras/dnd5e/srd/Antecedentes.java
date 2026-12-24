package br.com.flyrpg.regras.dnd5e.srd;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import br.com.flyrpg.regras.dnd5e.Antecedente;
import br.com.flyrpg.regras.dnd5e.Pericia;
import br.com.flyrpg.regras.dnd5e.Saberes;

/** Os antecedentes do SRD 5.1 (CC-BY 4.0). O SRD só traz o Acólito. */
public final class Antecedentes {

    public static final Antecedente ACOLITO = new Antecedente("acolito", "Acólito",
            Set.of(Pericia.INTUICAO, Pericia.RELIGIAO), Saberes.idiomas(2));

    private static final List<Antecedente> TODOS = List.of(ACOLITO);

    private Antecedentes() {
    }

    public static List<Antecedente> todos() {
        return TODOS;
    }

    public static Optional<Antecedente> porCodigo(String codigo) {
        return TODOS.stream().filter(a -> a.codigo().equals(codigo)).findFirst();
    }
}
