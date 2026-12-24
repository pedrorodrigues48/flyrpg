package br.com.flyrpg.mapa;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GradeDoMapaTest {

    private static final GradeDoMapa GRADE = GradeDoMapa.PADRAO;

    private static int[] primeiraLivre(Set<Long> ocupadas) {
        return GRADE.primeiraLivre(1, casa -> !ocupadas.contains(casa)).orElseThrow();
    }

    @Test
    void osCantosDaGradeSaoValidos() {
        assertDoesNotThrow(() -> GRADE.conferir(0, 0));
        assertDoesNotThrow(() -> GRADE.conferir(19, 14));
    }

    @Test
    void foraDaGradeEImpossivel() {
        assertThrows(IllegalArgumentException.class, () -> GRADE.conferir(-1, 0));
        assertThrows(IllegalArgumentException.class, () -> GRADE.conferir(20, 0));
        assertThrows(IllegalArgumentException.class, () -> GRADE.conferir(0, 15));
    }

    @Test
    void aPrimeiraCasaLivreLeDaEsquerdaParaADireitaEDeCimaParaBaixo() {
        assertArrayEquals(new int[] {0, 0}, primeiraLivre(Set.of()));
        assertArrayEquals(new int[] {2, 0}, primeiraLivre(Set.of(GRADE.chave(0, 0), GRADE.chave(1, 0))));
        // A primeira linha toda ocupada: segue para a linha de baixo
        Set<Long> linhaCheia = new java.util.HashSet<>();
        for (int x = 0; x < GRADE.largura(); x++) {
            linhaCheia.add(GRADE.chave(x, 0));
        }
        assertArrayEquals(new int[] {0, 1}, primeiraLivre(linhaCheia));
    }

    @Test
    void aFichaGrandeOcupaVariasCasasENaoPassaDaBorda() {
        GradeDoMapa pequena = new GradeDoMapa(5, 5);
        assertEquals(List.of(0L, 1L, 5L, 6L), pequena.casas(0, 0, 2));
        assertEquals(List.of(24L), pequena.casas(4, 4, 2));
        assertArrayEquals(new int[] {1, 0}, pequena.primeiraLivre(2, casa -> casa != 0).orElseThrow());
        assertTrue(pequena.primeiraLivre(2, casa -> false).isEmpty());
    }

    @Test
    void asLinhasSaemDaProporcaoDaImagem() {
        assertEquals(new GradeDoMapa(20, 10), GradeDoMapa.paraImagem(20, 2000, 1000));
        assertEquals(new GradeDoMapa(10, 50), GradeDoMapa.paraImagem(10, 100, 3000)); // comprida demais: para no limite
        assertThrows(RegraVioladaException.class, () -> GradeDoMapa.paraImagem(51, 100, 100));
    }
}
