package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.List;

/**
 * Quanto XP de monstros cada personagem "aguenta" num encontro, por nível e dificuldade.
 * Tabela "XP Budget per Character" do SRD 5.2 (CC-BY 4.0): o SRD 5.1 não traz esta tabela.
 * O orçamento do grupo é a soma dos orçamentos de cada personagem.
 */
public final class OrcamentoDeEncontro {

    /** As dificuldades, da mais fácil à mais difícil. */
    public enum Dificuldade {
        /** Abaixo do orçamento baixo: nem chega a ser um desafio. */
        FACIL,
        BAIXA,
        MODERADA,
        /** No orçamento alto ou acima dele. */
        ALTA
    }

    /** O orçamento de um personagem (ou do grupo todo) nas três dificuldades. */
    public record Orcamento(int baixa, int moderada, int alta) {

        public Orcamento somar(Orcamento outro) {
            return new Orcamento(baixa + outro.baixa, moderada + outro.moderada, alta + outro.alta);
        }
    }

    /** O encontro avaliado: quanto vale e qual dificuldade tem para este grupo. */
    public record Avaliacao(int xpTotal, Orcamento orcamento, Dificuldade dificuldade) {
    }

    /** Do nível 1 ao 20: baixa, moderada, alta. */
    private static final List<Orcamento> POR_NIVEL = List.of(
            new Orcamento(50, 75, 100), new Orcamento(100, 150, 200), new Orcamento(150, 225, 400),
            new Orcamento(250, 375, 500), new Orcamento(500, 750, 1_100), new Orcamento(600, 1_000, 1_400),
            new Orcamento(750, 1_300, 1_700), new Orcamento(1_000, 1_700, 2_100), new Orcamento(1_300, 2_000, 2_600),
            new Orcamento(1_600, 2_300, 3_100), new Orcamento(1_900, 2_900, 4_100), new Orcamento(2_200, 3_700, 4_700),
            new Orcamento(2_600, 4_200, 5_400), new Orcamento(2_900, 4_900, 6_200), new Orcamento(3_300, 5_400, 7_800),
            new Orcamento(3_800, 6_100, 9_800), new Orcamento(4_500, 7_200, 11_700), new Orcamento(5_000, 8_700, 14_200),
            new Orcamento(5_500, 10_700, 17_200), new Orcamento(6_400, 13_200, 22_000));

    private OrcamentoDeEncontro() {
    }

    public static Orcamento doNivel(int nivel) {
        if (nivel < 1 || nivel > Experiencia.NIVEL_MAXIMO) {
            throw new IllegalArgumentException("Nível precisa estar entre 1 e 20, veio " + nivel);
        }
        return POR_NIVEL.get(nivel - 1);
    }

    public static Orcamento doGrupo(List<Integer> niveis) {
        return niveis.stream().map(OrcamentoDeEncontro::doNivel).reduce(new Orcamento(0, 0, 0), Orcamento::somar);
    }

    /** O XP dos monstros somado, contra o orçamento do grupo. Sem personagens não há como medir. */
    public static Avaliacao avaliar(List<Integer> niveisDoGrupo, int xpDosMonstros) {
        if (niveisDoGrupo.isEmpty()) {
            throw new RegraVioladaException(List.of("O grupo precisa de pelo menos um personagem para medir a dificuldade"));
        }
        Orcamento orcamento = doGrupo(niveisDoGrupo);
        Dificuldade dificuldade = xpDosMonstros >= orcamento.alta() ? Dificuldade.ALTA
                : xpDosMonstros >= orcamento.moderada() ? Dificuldade.MODERADA
                : xpDosMonstros >= orcamento.baixa() ? Dificuldade.BAIXA
                : Dificuldade.FACIL;
        return new Avaliacao(xpDosMonstros, orcamento, dificuldade);
    }
}
