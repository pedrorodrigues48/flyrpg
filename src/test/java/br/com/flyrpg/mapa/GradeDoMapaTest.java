package br.com.flyrpg.mapa;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Set;
import org.junit.jupiter.api.Test;

class GradeDoMapaTest {

    @Test
    void osCantosDaGradeSaoValidos() {
        assertDoesNotThrow(() -> GradeDoMapa.conferir(0, 0));
        assertDoesNotThrow(() -> GradeDoMapa.conferir(19, 14));
    }

    @Test
    void foraDaGradeEImpossivel() {
        assertThrows(IllegalArgumentException.class, () -> GradeDoMapa.conferir(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> GradeDoMapa.conferir(20, 0));
        assertThrows(IllegalArgumentException.class, () -> GradeDoMapa.conferir(0, 15));
    }

    @Test
    void aPrimeiraCasaLivreLeDaEsquerdaParaADireitaEDeCimaParaBaixo() {
        assertArrayEquals(new int[] {0, 0}, GradeDoMapa.primeiraLivre(Set.of()));
        assertArrayEquals(new int[] {2, 0}, GradeDoMapa.primeiraLivre(Set.of(GradeDoMapa.chave(0, 0), GradeDoMapa.chave(1, 0))));
        // A primeira linha toda ocupada: segue para a linha de baixo
        Set<Long> linhaCheia = new java.util.HashSet<>();
        for (int x = 0; x < GradeDoMapa.LARGURA; x++) {
            linhaCheia.add(GradeDoMapa.chave(x, 0));
        }
        assertArrayEquals(new int[] {0, 1}, GradeDoMapa.primeiraLivre(linhaCheia));
    }
}
