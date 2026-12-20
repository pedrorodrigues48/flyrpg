package br.com.flyrpg.dados;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

class FonteAleatoriaPadraoTest {

    @Test
    void d6SempreCaiEntre1E6EUsaTodasAsFaces() {
        FonteAleatoria fonte = new FonteAleatoriaPadrao();
        Set<Integer> faces = new HashSet<>();

        for (int i = 0; i < 10_000; i++) {
            int valor = fonte.rolar(6);
            assertTrue(valor >= 1 && valor <= 6, "caiu " + valor);
            faces.add(valor);
        }

        assertEquals(Set.of(1, 2, 3, 4, 5, 6), faces);
    }
}
