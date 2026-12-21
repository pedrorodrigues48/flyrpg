package br.com.flyrpg.campanha;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CodigoDeConviteTest {

    @Test
    void temOitoCaracteresSemOsQueConfundem() {
        for (int i = 0; i < 200; i++) {
            assertThat(CodigoDeConvite.novo()).hasSize(8).matches("[A-Z2-9]+").doesNotContain("O", "I", "L");
        }
    }

    @Test
    void oDigitadoEmMinusculaEComEspacoVale() {
        assertThat(CodigoDeConvite.arrumar(" abcd2345 ")).isEqualTo("ABCD2345");
    }
}
