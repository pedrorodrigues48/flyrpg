package br.com.flyrpg.regras.dnd5e.srd;

import static br.com.flyrpg.regras.dnd5e.Atributo.CARISMA;
import static br.com.flyrpg.regras.dnd5e.Atributo.CONSTITUICAO;
import static br.com.flyrpg.regras.dnd5e.Atributo.DESTREZA;
import static br.com.flyrpg.regras.dnd5e.Atributo.FORCA;
import static br.com.flyrpg.regras.dnd5e.Atributo.INTELIGENCIA;
import static br.com.flyrpg.regras.dnd5e.Atributo.SABEDORIA;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import br.com.flyrpg.regras.dnd5e.Pericia;
import br.com.flyrpg.regras.dnd5e.Raca;
import br.com.flyrpg.regras.dnd5e.Saberes;
import br.com.flyrpg.regras.dnd5e.Tamanho;

/** As raças do SRD 5.1 (CC-BY 4.0). */
public final class Racas {

    /** O anão escolhe uma destas. */
    private static final Set<String> ANAO =
            Set.of("ferramentas-de-ferreiro", "suprimentos-de-cervejeiro", "ferramentas-de-pedreiro");

    public static final Raca ANAO_DA_COLINA = new Raca("anao-da-colina", "Anão da Colina",
            Tamanho.MEDIO, 25, Map.of(CONSTITUICAO, 2, SABEDORIA, 1),
            0, Set.of(), Set.of(), 0, 1, true, new Saberes(Set.of("comum", "anao"), 0, Set.of(), 1, ANAO))
            .comArmas("machado-de-batalha", "machadinha", "martelo-leve", "martelo-de-guerra");

    public static final Raca ALTO_ELFO = new Raca("alto-elfo", "Alto Elfo",
            Tamanho.MEDIO, 30, Map.of(DESTREZA, 2, INTELIGENCIA, 1),
            0, Set.of(), Set.of(Pericia.PERCEPCAO), 0, 0, false, Saberes.idiomas(1, "comum", "elfico"))
            .comArmas("espada-longa", "espada-curta", "arco-curto", "arco-longo");

    public static final Raca HALFLING_PES_LEVES = new Raca("halfling-pes-leves", "Halfling Pés-Leves",
            Tamanho.PEQUENO, 25, Map.of(DESTREZA, 2, CARISMA, 1),
            0, Set.of(), Set.of(), 0, 0, false, Saberes.idiomas(0, "comum", "halfling"));

    public static final Raca HUMANO = new Raca("humano", "Humano",
            Tamanho.MEDIO, 30,
            Map.of(FORCA, 1, DESTREZA, 1, CONSTITUICAO, 1, INTELIGENCIA, 1, SABEDORIA, 1, CARISMA, 1),
            0, Set.of(), Set.of(), 0, 0, false, Saberes.idiomas(1, "comum"));

    public static final Raca DRACONATO = new Raca("draconato", "Draconato",
            Tamanho.MEDIO, 30, Map.of(FORCA, 2, CARISMA, 1),
            0, Set.of(), Set.of(), 0, 0, false, Saberes.idiomas(0, "comum", "draconico"));

    public static final Raca GNOMO_DAS_ROCHAS = new Raca("gnomo-das-rochas", "Gnomo das Rochas",
            Tamanho.PEQUENO, 25, Map.of(INTELIGENCIA, 2, CONSTITUICAO, 1),
            0, Set.of(), Set.of(), 0, 0, false, new Saberes(Set.of("comum", "gnomico"), 0, Set.of("ferramentas-de-funileiro"), 0, Set.of()));

    public static final Raca MEIO_ELFO = new Raca("meio-elfo", "Meio-Elfo",
            Tamanho.MEDIO, 30, Map.of(CARISMA, 2),
            2, Set.of(CARISMA), Set.of(), 2, 0, false, Saberes.idiomas(1, "comum", "elfico"));

    public static final Raca MEIO_ORC = new Raca("meio-orc", "Meio-Orc",
            Tamanho.MEDIO, 30, Map.of(FORCA, 2, CONSTITUICAO, 1),
            0, Set.of(), Set.of(Pericia.INTIMIDACAO), 0, 0, false, Saberes.idiomas(0, "comum", "orc"), Set.of(), true, "", null, false);

    public static final Raca TIEFLING = new Raca("tiefling", "Tiefling",
            Tamanho.MEDIO, 30, Map.of(INTELIGENCIA, 1, CARISMA, 2),
            0, Set.of(), Set.of(), 0, 0, false, Saberes.idiomas(0, "comum", "infernal"));

    private static final List<Raca> TODAS = List.of(
            ANAO_DA_COLINA, ALTO_ELFO, HALFLING_PES_LEVES, HUMANO, DRACONATO,
            GNOMO_DAS_ROCHAS, MEIO_ELFO, MEIO_ORC, TIEFLING);

    private Racas() {
    }

    public static List<Raca> todas() {
        return TODAS;
    }

    public static Optional<Raca> porCodigo(String codigo) {
        return TODAS.stream().filter(r -> r.codigo().equals(codigo)).findFirst();
    }
}
