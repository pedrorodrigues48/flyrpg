package br.com.flyrpg.mapa;

import java.util.Set;

/** A grade fixa do mapa: 20 colunas por 15 linhas, com a casa (0,0) no canto de cima à esquerda. */
public final class GradeDoMapa {

    public static final int LARGURA = 20;
    public static final int ALTURA = 15;

    private GradeDoMapa() {
    }

    public static void conferir(int x, int y) {
        if (x < 0 || x >= LARGURA || y < 0 || y >= ALTURA) {
            throw new IllegalArgumentException(
                    "Essa casa está fora do mapa (coluna 0 a " + (LARGURA - 1) + ", linha 0 a " + (ALTURA - 1) + ")");
        }
    }

    /** A primeira casa livre, lendo da esquerda para a direita e de cima para baixo. */
    public static int[] primeiraLivre(Set<Long> ocupadas) {
        for (int y = 0; y < ALTURA; y++) {
            for (int x = 0; x < LARGURA; x++) {
                if (!ocupadas.contains(chave(x, y))) {
                    return new int[] {x, y};
                }
            }
        }
        throw new IllegalStateException("O mapa está cheio");
    }

    public static long chave(int x, int y) {
        return (long) y * LARGURA + x;
    }
}
