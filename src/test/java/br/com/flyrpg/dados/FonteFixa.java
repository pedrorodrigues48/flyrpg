package br.com.flyrpg.dados;

import java.util.ArrayDeque;
import java.util.Deque;

/** Fonte de teste: devolve os números que o teste mandou, na ordem. */
public final class FonteFixa implements FonteAleatoria {

    private final Deque<Integer> valores = new ArrayDeque<>();

    public FonteFixa(int... valores) {
        for (int valor : valores) {
            this.valores.add(valor);
        }
    }

    @Override
    public int rolar(int faces) {
        if (valores.isEmpty()) {
            throw new IllegalStateException("O teste não preparou números suficientes");
        }
        return valores.poll();
    }
}
