package br.com.flyrpg.regras.dnd5e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ProficienciaTest {

    @ParameterizedTest(name = "nível {0} dá bônus +{1}")
    @CsvSource({
            "1, 2",
            "4, 2",
            "5, 3",
            "8, 3",
            "9, 4",
            "12, 4",
            "13, 5",
            "16, 5",
            "17, 6",
            "20, 6"
    })
    void bonusComecaEm2ESobeACada4Niveis(int nivel, int esperado) {
        assertEquals(esperado, Proficiencia.bonusPorNivel(nivel));
    }

    @ParameterizedTest(name = "nível {0} é recusado")
    @ValueSource(ints = {0, 21})
    void nivelForaDe1a20EhRecusado(int nivel) {
        assertThrows(IllegalArgumentException.class, () -> Proficiencia.bonusPorNivel(nivel));
    }
}
