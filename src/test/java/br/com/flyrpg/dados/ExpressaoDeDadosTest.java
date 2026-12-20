package br.com.flyrpg.dados;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import br.com.flyrpg.dados.ExpressaoDeDados.GrupoDeDados;

class ExpressaoDeDadosTest {

    @Test
    void leDadosEBonus() {
        ExpressaoDeDados expressao = ExpressaoDeDados.ler("2d6+3");

        assertEquals(List.of(new GrupoDeDados(1, 2, 6)), expressao.grupos());
        assertEquals(3, expressao.bonus());
    }

    @Test
    void leVariosGruposComSinais() {
        ExpressaoDeDados expressao = ExpressaoDeDados.ler("1d8+1d6-1d4-1");

        assertEquals(List.of(
                new GrupoDeDados(1, 1, 8),
                new GrupoDeDados(1, 1, 6),
                new GrupoDeDados(-1, 1, 4)), expressao.grupos());
        assertEquals(-1, expressao.bonus());
    }

    @ParameterizedTest(name = "\"{0}\" vira \"{1}\"")
    @CsvSource({
            "d20, 1d20",
            "' 2D6 + 3 ', 2d6+3",
            "1d20+2+3, 1d20+5",
            "1d4-1, 1d4-1",
            "4d6+0, 4d6",
            "+1d8, 1d8"
    })
    void aceitaEspacosMaiusculasEEscreveNoFormatoPadrao(String digitado, String padrao) {
        assertEquals(padrao, ExpressaoDeDados.ler(digitado).toString());
    }

    @ParameterizedTest(name = "\"{0}\" é recusada")
    @ValueSource(strings = {"", "   ", "abc", "2d", "d", "2d6++3", "2d6+", "0d6", "2d1", "2d101", "101d6", "5", "2x6"})
    void expressaoForaDoFormatoEhRecusada(String texto) {
        assertThrows(IllegalArgumentException.class, () -> ExpressaoDeDados.ler(texto));
    }

    @Test
    void nuloEhRecusado() {
        assertThrows(IllegalArgumentException.class, () -> ExpressaoDeDados.ler(null));
    }

    @Test
    void contaQuantosD20Tem() {
        assertEquals(1, ExpressaoDeDados.ler("1d20+5").quantidadeDeD20());
        assertEquals(2, ExpressaoDeDados.ler("2d20").quantidadeDeD20());
        assertEquals(0, ExpressaoDeDados.ler("2d6").quantidadeDeD20());
    }
}
