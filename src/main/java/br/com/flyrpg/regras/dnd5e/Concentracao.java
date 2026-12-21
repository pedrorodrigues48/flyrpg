package br.com.flyrpg.regras.dnd5e;

/**
 * A regra de manter concentração quando leva dano: salvaguarda de CON
 * com CD 10 ou metade do dano, o que for maior. Cada fonte de dano pede um teste.
 */
public final class Concentracao {

    public static final int CD_MINIMA = 10;

    private Concentracao() {
    }

    public static int cdAoSofrer(int dano) {
        if (dano < 0) {
            throw new IllegalArgumentException("Dano não pode ser negativo");
        }
        return Math.max(CD_MINIMA, dano / 2);
    }

    /**
     * O resultado da salvaguarda de CON depois do dano.
     *
     * @param resultadoDoTeste o total da salvaguarda (dado + modificadores), rolado pelo Rolador
     */
    public static MagiasDoPersonagem aposDano(MagiasDoPersonagem magias, int dano, int resultadoDoTeste) {
        if (magias.concentracao().isEmpty()) {
            return magias;
        }
        return resultadoDoTeste >= cdAoSofrer(dano) ? magias : magias.semConcentracao();
    }

    /** Ficar incapacitado (ou morrer) derruba a concentração na hora, sem teste. */
    public static MagiasDoPersonagem aposCondicoes(MagiasDoPersonagem magias, Condicoes condicoes) {
        if (magias.concentracao().isPresent() && (condicoes.incapacitado() || condicoes.morto())) {
            return magias.semConcentracao();
        }
        return magias;
    }
}
