package br.com.flyrpg.regras.dnd5e;

/**
 * A Destruição Divina do Paladino: depois de acertar com uma arma corpo a corpo, ele gasta um espaço de magia
 * para somar dano radiante.
 */
public final class DestruicaoDivina {

    /** A característica que dá isto, em classes.json. */
    public static final String CHAVE = "paladino/destruicao-divina";

    private static final int DADOS_NO_PRIMEIRO_CIRCULO = 2;
    private static final int MAXIMO_DE_DADOS = 5;

    private DestruicaoDivina() {
    }

    /**
     * @param circulo           o do espaço gasto
     * @param mortoVivoOuInfero +1d8, mesmo passando do máximo
     * @param critico           o crítico dobra estes dados também
     */
    public static String dano(int circulo, boolean mortoVivoOuInfero, boolean critico) {
        if (circulo < 1) {
            throw new IllegalArgumentException("O espaço vai do 1º círculo para cima, veio " + circulo);
        }
        int dados = Math.min(DADOS_NO_PRIMEIRO_CIRCULO + circulo - 1, MAXIMO_DE_DADOS) + (mortoVivoOuInfero ? 1 : 0);
        return (critico ? dados * 2 : dados) + "d8";
    }
}
