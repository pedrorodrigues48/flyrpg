package br.com.flyrpg.dados;

import java.util.concurrent.ThreadLocalRandom;

/** A fonte de verdade do jogo: números aleatórios. */
public final class FonteAleatoriaPadrao implements FonteAleatoria {

    @Override
    public int rolar(int faces) {
        return ThreadLocalRandom.current().nextInt(1, faces + 1);
    }
}
