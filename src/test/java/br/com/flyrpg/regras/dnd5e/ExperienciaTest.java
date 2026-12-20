package br.com.flyrpg.regras.dnd5e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ExperienciaTest {

    @ParameterizedTest(name = "nível {0} precisa de {1} XP")
    @CsvSource({"1, 0", "2, 300", "3, 900", "5, 6500", "11, 85000", "19, 305000", "20, 355000"})
    void xpMinimoDeCadaNivel(int nivel, int xp) {
        assertEquals(xp, Experiencia.xpParaONivel(nivel));
    }

    @ParameterizedTest(name = "{0} XP é nível {1}")
    @CsvSource({"0, 1", "299, 1", "300, 2", "899, 2", "900, 3", "354999, 19", "355000, 20", "1000000, 20"})
    void nivelPeloXp(int xp, int nivel) {
        assertEquals(nivel, Experiencia.nivelComXp(xp));
    }

    @Test
    void asDuasContasConcordamEmTodosOsNiveis() {
        for (int nivel = 2; nivel <= Experiencia.NIVEL_MAXIMO; nivel++) {
            int xp = Experiencia.xpParaONivel(nivel);
            assertEquals(nivel, Experiencia.nivelComXp(xp), "chegando no nível " + nivel);
            assertEquals(nivel - 1, Experiencia.nivelComXp(xp - 1), "1 XP antes do nível " + nivel);
        }
    }

    @Test
    void recusaXpNegativoENivelForaDaTabela() {
        assertThrows(IllegalArgumentException.class, () -> Experiencia.nivelComXp(-1));
        assertThrows(IllegalArgumentException.class, () -> Experiencia.xpParaONivel(0));
        assertThrows(IllegalArgumentException.class, () -> Experiencia.xpParaONivel(21));
    }
}
