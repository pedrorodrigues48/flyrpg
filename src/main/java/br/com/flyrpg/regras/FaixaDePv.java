package br.com.flyrpg.regras;

/**
 * Como o personagem parece estar, sem dizer o número: é o que os outros jogadores veem na mesa.
 * Os PV temporários não entram na conta.
 */
public enum FaixaDePv {
    CHEIO,
    /** Metade dos PV ou menos. */
    BAIXO,
    /** Um quarto dos PV ou menos. */
    CRITICO,
    /** A 0 PV. */
    CAIDO,
    MORTO;

    public static FaixaDePv de(int atual, int maximo, boolean morto) {
        if (morto) {
            return MORTO;
        }
        if (atual == 0) {
            return CAIDO;
        }
        if (atual * 4 <= maximo) {
            return CRITICO;
        }
        return atual * 2 <= maximo ? BAIXO : CHEIO;
    }

    /** Para monstros, que não têm teste contra a morte: a 0 PV está morto. */
    public static FaixaDePv deMonstro(int atual, int maximo) {
        if (atual <= 0) {
            return MORTO;
        }
        if (atual * 4 <= maximo) {
            return CRITICO;
        }
        return atual * 2 <= maximo ? BAIXO : CHEIO;
    }
}
