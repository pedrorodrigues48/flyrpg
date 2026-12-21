package br.com.flyrpg.regras.dnd5e.srd;

import static br.com.flyrpg.regras.dnd5e.Atributo.CARISMA;
import static br.com.flyrpg.regras.dnd5e.Atributo.INTELIGENCIA;
import static br.com.flyrpg.regras.dnd5e.Atributo.SABEDORIA;
import static br.com.flyrpg.regras.dnd5e.TipoDeConjurador.COMPLETO;
import static br.com.flyrpg.regras.dnd5e.TipoDeConjurador.MEIO;
import static br.com.flyrpg.regras.dnd5e.TipoDeConjurador.PACTO;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import br.com.flyrpg.regras.dnd5e.Classe;
import br.com.flyrpg.regras.dnd5e.Conjuracao;

/**
 * A conjuração das classes do SRD 5.1. Bárbaro, Guerreiro, Monge e Ladino não conjuram.
 */
public final class Conjuracoes {

    private static final List<Integer> NENHUMA = List.of();

    public static final Conjuracao BARDO = new Conjuracao("bardo", COMPLETO, CARISMA, false, true,
            truques(2, 3, 4),
            List.of(4, 5, 6, 7, 8, 9, 10, 11, 12, 14, 15, 15, 16, 18, 19, 19, 20, 22, 22, 22));

    public static final Conjuracao CLERIGO = new Conjuracao("clerigo", COMPLETO, SABEDORIA, true, true,
            truques(3, 4, 5), NENHUMA);

    public static final Conjuracao DRUIDA = new Conjuracao("druida", COMPLETO, SABEDORIA, true, true,
            truques(2, 3, 4), NENHUMA);

    public static final Conjuracao PALADINO = new Conjuracao("paladino", MEIO, CARISMA, true, false,
            truques(0, 0, 0), NENHUMA);

    public static final Conjuracao PATRULHEIRO = new Conjuracao("patrulheiro", MEIO, SABEDORIA, false, false,
            truques(0, 0, 0),
            List.of(0, 2, 3, 3, 4, 4, 5, 5, 6, 6, 7, 7, 8, 8, 9, 9, 10, 10, 11, 11));

    public static final Conjuracao FEITICEIRO = new Conjuracao("feiticeiro", COMPLETO, CARISMA, false, false,
            truques(4, 5, 6),
            List.of(2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 12, 13, 13, 14, 14, 15, 15, 15, 15));

    public static final Conjuracao BRUXO = new Conjuracao("bruxo", PACTO, CARISMA, false, false,
            truques(2, 3, 4),
            List.of(2, 3, 4, 5, 6, 7, 8, 9, 10, 10, 11, 11, 12, 12, 13, 13, 14, 14, 15, 15));

    public static final Conjuracao MAGO = new Conjuracao("mago", COMPLETO, INTELIGENCIA, true, true,
            truques(3, 4, 5), NENHUMA);

    private static final List<Conjuracao> TODAS = List.of(
            BARDO, CLERIGO, DRUIDA, PALADINO, PATRULHEIRO, FEITICEIRO, BRUXO, MAGO);

    private Conjuracoes() {
    }

    public static List<Conjuracao> todas() {
        return TODAS;
    }

    /** A conjuração da classe, ou vazio se ela não conjura. */
    public static Optional<Conjuracao> da(Classe classe) {
        return TODAS.stream().filter(c -> c.codigoDaClasse().equals(classe.codigo())).findFirst();
    }

    /** Truques sabidos: nos níveis 1 a 3, 4 a 9 e 10 a 20. */
    private static List<Integer> truques(int doNivel1, int doNivel4, int doNivel10) {
        List<Integer> tabela = new ArrayList<>();
        for (int nivel = 1; nivel <= 20; nivel++) {
            tabela.add(nivel >= 10 ? doNivel10 : nivel >= 4 ? doNivel4 : doNivel1);
        }
        return tabela;
    }
}
