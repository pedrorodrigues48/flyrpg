package br.com.flyrpg.regras.dnd5e.srd;

import br.com.flyrpg.regras.dnd5e.CategoriaDeArma;
import br.com.flyrpg.regras.dnd5e.Classe;
import br.com.flyrpg.regras.dnd5e.NivelDeClasse;
import br.com.flyrpg.regras.dnd5e.Raca;
import br.com.flyrpg.regras.dnd5e.TreinoComArmas;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** A proficiência com armas que cada classe e raça do SRD 5.1 dá. O TreinosTest confere com a fonte. */
public final class Treinos {

    static final TreinoComArmas TODAS =
            new TreinoComArmas(Set.of(CategoriaDeArma.SIMPLES, CategoriaDeArma.MARCIAL), Set.of());
    static final TreinoComArmas SIMPLES = simplesE();
    private static final TreinoComArmas DE_LADINO_E_BARDO =
            simplesE("espada-longa", "rapieira", "espada-curta", "besta-de-mao");
    private static final TreinoComArmas DE_MAGO_E_FEITICEIRO =
            so("adaga", "dardo", "funda", "bordao", "besta-leve");

    private static final Map<String, TreinoComArmas> POR_CLASSE = Map.ofEntries(
            Map.entry("barbaro", TODAS),
            Map.entry("bardo", DE_LADINO_E_BARDO),
            Map.entry("bruxo", SIMPLES),
            Map.entry("clerigo", SIMPLES),
            Map.entry("druida", so("clava", "adaga", "lanca-de-arremesso", "maca", "bordao", "foice-curta", "lanca",
                    "dardo", "funda", "cimitarra")),
            Map.entry("feiticeiro", DE_MAGO_E_FEITICEIRO),
            Map.entry("guerreiro", TODAS),
            Map.entry("ladino", DE_LADINO_E_BARDO),
            Map.entry("mago", DE_MAGO_E_FEITICEIRO),
            Map.entry("monge", simplesE("espada-curta")),
            Map.entry("paladino", TODAS),
            Map.entry("patrulheiro", TODAS));

    private static final Map<String, TreinoComArmas> POR_RACA = Map.of(
            "anao-da-colina", so("machado-de-batalha", "machadinha", "martelo-leve", "martelo-de-guerra"),
            "alto-elfo", so("espada-longa", "espada-curta", "arco-curto", "arco-longo"));

    private Treinos() {
    }

    public static TreinoComArmas de(Classe classe, Raca raca) {
        return daClasse(classe.codigo()).mais(daRaca(raca.codigo()));
    }

    /** A primeira classe dá o treino inteiro; as outras, só o que a multiclasse dá. */
    public static TreinoComArmas de(List<NivelDeClasse> classes, Raca raca) {
        TreinoComArmas treino = de(classes.getFirst().classe(), raca);
        for (NivelDeClasse outra : classes.subList(1, classes.size())) {
            treino = treino.mais(Multiclasses.da(outra.classe()).treino());
        }
        return treino;
    }

    static TreinoComArmas daClasse(String codigo) {
        return POR_CLASSE.getOrDefault(codigo, TreinoComArmas.NENHUM);
    }

    static TreinoComArmas daRaca(String codigo) {
        return POR_RACA.getOrDefault(codigo, TreinoComArmas.NENHUM);
    }

    private static TreinoComArmas simplesE(String... armas) {
        return new TreinoComArmas(Set.of(CategoriaDeArma.SIMPLES), Set.of(armas));
    }

    private static TreinoComArmas so(String... armas) {
        return new TreinoComArmas(Set.of(), Set.of(armas));
    }
}
