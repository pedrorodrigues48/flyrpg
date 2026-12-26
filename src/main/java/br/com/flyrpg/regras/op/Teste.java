package br.com.flyrpg.regras.op;

/** Um teste: tantos d20 quanto o atributo, fica o maior e soma o bônus. Sem dado nenhum, 2d20 e fica o menor. */
public record Teste(int dados, boolean ficaOMenor, int bonus) {

    /** Sem dado nenhum rola estes, e mais um por dado que faltou. */
    private static final int SEM_ATRIBUTO = 2;

    /** @param dadosAMais os que uma condição tira (negativo) ou uma ajuda dá */
    public static Teste de(int atributo, int dadosAMais, int bonus) {
        int quantos = atributo + dadosAMais;
        return quantos >= 1 ? new Teste(quantos, false, bonus)
                : new Teste(SEM_ATRIBUTO - quantos, true, bonus);
    }

    /** O mesmo teste com uma ajuda ou penalidade do momento. */
    public Teste com(int dadosAMais, int bonusAMais) {
        return de((ficaOMenor ? SEM_ATRIBUTO - dados : dados) + dadosAMais, 0, bonus + bonusAMais);
    }

    /** "3d20+5" */
    public String expressao() {
        return dados + "d20" + (bonus > 0 ? "+" + bonus : bonus < 0 ? "" + bonus : "");
    }
}
