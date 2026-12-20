package br.com.flyrpg.regras.dnd5e;

/**
 * Regra: o bônus de proficiência começa em +2 no nível 1
 * e sobe +1 a cada 4 níveis (5, 9, 13, 17), até +6.
 */
public final class Proficiencia {

    public static final int NIVEL_MINIMO = 1;
    public static final int NIVEL_MAXIMO = 20;

    private Proficiencia() {
    }

    public static int bonusPorNivel(int nivel) {
        if (nivel < NIVEL_MINIMO || nivel > NIVEL_MAXIMO) {
            throw new IllegalArgumentException(
                    "Nível deve ficar entre 1 e 20, veio " + nivel);
        }
        return 2 + (nivel - 1) / 4;
    }
}
