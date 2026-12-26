package br.com.flyrpg.regras.dnd5e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.regras.dnd5e.RolagemDaMagia.OQue;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class MagiaTest {

    private static Magia magia(int circulo, Magia.Ataque ataque, Magia.Projeteis projeteis, RolagemDaMagia... rolagens) {
        return new Magia("x", "X", circulo, EscolaDeMagia.EVOCACAO, false, false, Set.of("mago"), "1 ação", "9 m",
                "Instantânea", "V", null, "Faz algo.", null, ataque, null, null, List.of(rolagens), projeteis, false);
    }

    private static RolagemDaMagia dano(String dados, String aMais, int aCada, boolean somaAtributo) {
        return new RolagemDaMagia(OQue.DANO, dados, aMais, aCada, somaAtributo, TipoDeDano.FOGO);
    }

    @Test
    void circuloForaDe0A9EhRecusado() {
        assertThatThrownBy(() -> magia(10, null, null)).isInstanceOf(IllegalArgumentException.class);
        assertThat(magia(0, null, null).truque()).isTrue();
        assertThat(magia(1, null, null).truque()).isFalse();
    }

    @Test
    void cresceComOCirculoDoEspacoETruqueComONivel() {
        Magia terceiro = magia(3, null, null);
        assertThat(terceiro.passos(3, 20)).isZero();
        assertThat(terceiro.passos(5, 9)).isEqualTo(2);
        assertThat(terceiro.passos(0, 9)).as("ritual conta como o círculo da magia").isZero();

        Magia truque = magia(0, null, null);
        assertThat(List.of(1, 4, 5, 10, 11, 16, 17, 20)).extracting(nivel -> truque.passos(0, nivel))
                .containsExactly(0, 0, 1, 1, 2, 2, 3, 3);
    }

    @Test
    void aRolagemSomaOQueCresceuEOModificador() {
        assertThat(dano("8d6", "1d6", 1, false).expressao(2, 4)).isEqualTo("10d6");
        assertThat(dano("3d4+3", "1d4+1", 1, false).expressao(1, 4)).isEqualTo("4d4+4");
        assertThat(dano("1d4+4", "5", 1, false).expressao(2, 0)).isEqualTo("1d4+14");
        assertThat(dano("70", "10", 1, false).expressao(3, 0)).isEqualTo("100");
        assertThat(dano("1d8", "1d8", 2, true).expressao(3, 4)).as("a cada dois círculos").isEqualTo("2d8+4");
        assertThat(dano("1d8", null, 0, true).expressao(3, -1)).isEqualTo("1d8-1");
    }

    @Test
    void dadosImpossiveisSaoRecusadosAoCriarENaoAoConjurar() {
        assertThatThrownBy(() -> dano("muito", null, 1, false)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> dano(" ", null, 1, false)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> dano("90d6", "10d6", 1, false)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> dano("60d6", null, 1, false)).as("o crítico passaria de 100 dados")
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void variosAtaquesCrescemComOCirculo() {
        Magia raios = magia(2, Magia.Ataque.A_DISTANCIA, new Magia.Projeteis(3, 1), dano("2d6", null, 1, false));

        assertThat(raios.vezes(0)).isEqualTo(3);
        assertThat(raios.vezes(2)).isEqualTo(5);
        assertThat(magia(1, null, null).vezes(4)).isEqualTo(1);
    }

    @Test
    void dizTudoOQueFaltaNumaMagiaCriada() {
        Magia vazia = new Magia("x", "X", 1, null, false, false, null, null, null, null, null, null, " ", null, null, null,
                null, null, new Magia.Projeteis(2, 0), false);

        assertThat(vazia.erros()).containsExactlyInAnyOrder("Escolha a escola da magia",
                "Escolha pelo menos uma classe que aprende esta magia", "Escreva o que a magia faz",
                "Só uma magia de ataque faz vários ataques");
        assertThat(magia(1, null, null).erros()).isEmpty();
    }
}
