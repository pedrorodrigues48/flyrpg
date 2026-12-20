package br.com.flyrpg.regras.dnd5e;

/**
 * A tabela de experiência do SRD: quantos XP o personagem precisa pra cada nível.
 */
public final class Experiencia {

    /** XP mínimo de cada nível. A posição 0 é o nível 1. */
    private static final int[] XP_MINIMO = {
            0, 300, 900, 2_700, 6_500, 14_000, 23_000, 34_000, 48_000, 64_000,
            85_000, 100_000, 120_000, 140_000, 165_000, 195_000, 225_000, 265_000, 305_000, 355_000
    };

    public static final int NIVEL_MAXIMO = XP_MINIMO.length;

    private Experiencia() {
    }

    /** XP mínimo pra estar no nível. Nível 2 precisa de 300. */
    public static int xpParaONivel(int nivel) {
        if (nivel < 1 || nivel > NIVEL_MAXIMO) {
            throw new IllegalArgumentException("Nível precisa estar entre 1 e " + NIVEL_MAXIMO + ", veio " + nivel);
        }
        return XP_MINIMO[nivel - 1];
    }

    /** Em que nível fica quem tem esse XP. 299 XP ainda é nível 1. */
    public static int nivelComXp(int xp) {
        if (xp < 0) {
            throw new IllegalArgumentException("XP não pode ser negativo, veio " + xp);
        }
        int nivel = 1;
        while (nivel < NIVEL_MAXIMO && xp >= XP_MINIMO[nivel]) {
            nivel++;
        }
        return nivel;
    }
}
