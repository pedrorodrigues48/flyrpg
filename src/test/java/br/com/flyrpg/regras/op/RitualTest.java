package br.com.flyrpg.regras.op;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.regras.op.Ritual.Forma;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

class RitualTest {

    @Test
    void cadaCirculoCusta1TresSeisE10() {
        assertThat(IntStream.rangeClosed(1, 4).map(Ritual::custoDoCirculo)).containsExactly(1, 3, 6, 10);
    }

    @Test
    void asFormasMaioresCustamMais() {
        Ritual ritual = um(2, Elemento.SANGUE, 3, null);
        assertThat(ritual.custo(Forma.PADRAO)).isEqualTo(3);
        assertThat(ritual.custo(Forma.DISCENTE)).isEqualTo(6);
        assertThat(ritual.custo(Forma.VERDADEIRO)).isNull();
    }

    @Test
    void oPrecoDoParanormalEDt20MaisOPeGasto() {
        assertThat(Ritual.dtDoPreco(3)).isEqualTo(23);
        assertThat(um(1, Elemento.SANGUE, null, null).sanidadePerdida(3, false)).isEqualTo(3);
        assertThat(um(1, Elemento.SANGUE, null, null).sanidadePerdida(3, true)).isZero();
    }

    @Test
    void osDeMedoCobramSempre() {
        assertThat(um(4, Elemento.MEDO, null, null).sanidadePerdida(10, true)).isEqualTo(10);
    }

    private static Ritual um(int circulo, Elemento elemento, Integer discente, Integer verdadeiro) {
        return new Ritual("r", "R", elemento, circulo, "Padrão", "Toque", "1 ser", "Cena", null, null, discente, verdadeiro, "");
    }
}
