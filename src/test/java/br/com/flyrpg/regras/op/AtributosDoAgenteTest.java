package br.com.flyrpg.regras.op;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AtributosDoAgenteTest {

    @Test
    void comecamEm1ComQuatroPontosParaDistribuir() {
        assertThat(new Atributos(1, 1, 1, 1, 1).pontosQueSobram()).isEqualTo(4);
        assertThat(new Atributos(3, 3, 1, 1, 1).errosDaCriacao()).isEmpty();
    }

    @Test
    void naCriacaoNenhumPassaDe3() {
        assertThat(new Atributos(4, 2, 1, 1, 1).errosDaCriacao()).containsExactly("Agilidade fica entre 0 e 3 na criação");
    }

    @Test
    void baixarUmPara0DaMaisUmPonto() {
        assertThat(new Atributos(3, 3, 2, 1, 0).errosDaCriacao()).isEmpty();
    }

    @Test
    void soUmPodeFicarEm0() {
        assertThat(new Atributos(3, 3, 3, 0, 0).errosDaCriacao()).containsExactly("Só um atributo pode ficar em 0");
    }

    @Test
    void dizQuantoFaltaOuPassou() {
        assertThat(new Atributos(2, 2, 2, 1, 1).errosDaCriacao()).containsExactly("Falta distribuir 1 ponto de atributo");
        assertThat(new Atributos(3, 3, 2, 2, 1).errosDaCriacao()).containsExactly("Passaram 2 pontos de atributo");
    }
}
