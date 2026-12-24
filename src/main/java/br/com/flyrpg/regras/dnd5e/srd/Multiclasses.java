package br.com.flyrpg.regras.dnd5e.srd;

import static br.com.flyrpg.regras.dnd5e.Atributo.CARISMA;
import static br.com.flyrpg.regras.dnd5e.Atributo.DESTREZA;
import static br.com.flyrpg.regras.dnd5e.Atributo.FORCA;
import static br.com.flyrpg.regras.dnd5e.Atributo.INTELIGENCIA;
import static br.com.flyrpg.regras.dnd5e.Atributo.SABEDORIA;

import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.Classe;
import br.com.flyrpg.regras.dnd5e.Multiclasse;
import br.com.flyrpg.regras.dnd5e.TreinoComArmas;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Requisitos e proficiências de multiclasse do SRD 5.1. O MulticlasseTest confere com a fonte. */
public final class Multiclasses {

    private static final Map<String, Multiclasse> POR_CLASSE = Stream.of(
            de(Classes.BARBARO, 0, Treinos.TODAS, FORCA),
            de(Classes.BARDO, 1, TreinoComArmas.NENHUM, CARISMA),
            de(Classes.BRUXO, 0, Treinos.SIMPLES, CARISMA),
            de(Classes.CLERIGO, 0, TreinoComArmas.NENHUM, SABEDORIA),
            de(Classes.DRUIDA, 0, TreinoComArmas.NENHUM, SABEDORIA),
            de(Classes.FEITICEIRO, 0, TreinoComArmas.NENHUM, CARISMA),
            new Multiclasse("guerreiro", List.of(FORCA, DESTREZA), true, Treinos.TODAS, 0, Set.of()),
            de(Classes.LADINO, 1, TreinoComArmas.NENHUM, DESTREZA),
            de(Classes.MAGO, 0, TreinoComArmas.NENHUM, INTELIGENCIA),
            de(Classes.MONGE, 0, Treinos.daClasse("monge"), DESTREZA, SABEDORIA),
            de(Classes.PALADINO, 0, Treinos.TODAS, FORCA, CARISMA),
            de(Classes.PATRULHEIRO, 1, Treinos.TODAS, DESTREZA, SABEDORIA))
            .collect(Collectors.toUnmodifiableMap(Multiclasse::classe, Function.identity()));

    private Multiclasses() {
    }

    public static Multiclasse da(Classe classe) {
        return POR_CLASSE.get(classe.codigo());
    }

    private static Multiclasse de(Classe classe, int pericias, TreinoComArmas treino, Atributo... requisitos) {
        return new Multiclasse(classe.codigo(), List.of(requisitos), false, treino, pericias,
                pericias == 0 ? Set.of() : classe.opcoesDePericia());
    }
}
