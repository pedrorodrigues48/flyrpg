package br.com.flyrpg.regras.dnd5e;

/**
 * Regra: modificador = (valor - 10) / 2, arredondado pra baixo.
 * Valores de atributo vão de 1 a 30.
 */
public final class Modificadores {

    public static final int VALOR_MINIMO = 1;
    public static final int VALOR_MAXIMO = 30;

    private Modificadores() {
    }

    public static int de(int valor) {
        if (valor < VALOR_MINIMO || valor > VALOR_MAXIMO) {
            throw new IllegalArgumentException(
                    "Valor de atributo deve ficar entre 1 e 30, veio " + valor);
        }
        // floorDiv arredonda pra baixo também nos negativos: (9 - 10) / 2 = -1, não 0.
        return Math.floorDiv(valor - 10, 2);
    }
}
