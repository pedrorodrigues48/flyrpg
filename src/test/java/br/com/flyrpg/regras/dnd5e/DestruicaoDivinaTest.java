package br.com.flyrpg.regras.dnd5e;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DestruicaoDivinaTest {

    @ParameterizedTest
    @CsvSource({
            "1, false, false, 2d8",
            "2, false, false, 3d8",
            "4, false, false, 5d8",
            "5, false, false, 5d8", // o máximo
            "5, true, false, 6d8",
            "1, true, false, 3d8",
            "1, false, true, 4d8",
            "2, true, true, 8d8"})
    void osDadosCrescemComOCirculo(int circulo, boolean mortoVivoOuInfero, boolean critico, String dano) {
        assertThat(DestruicaoDivina.dano(circulo, mortoVivoOuInfero, critico)).isEqualTo(dano);
    }
}
