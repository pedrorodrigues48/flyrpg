package br.com.flyrpg.regras.dnd5e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class DanoTest {

    @Test
    void oBonusEntraNaExpressao() {
        assertEquals("1d8+3", Dano.somar("1d8", 3));
        assertEquals("1d8-1", Dano.somar("1d8", -1));
        assertEquals("1d8", Dano.somar("1d8", 0));
        assertEquals("2d6+5", Dano.somar("2d6+2", 3));
    }

    @Test
    void noCriticoDobramOsDadosENaoOBonus() {
        assertEquals("2d8+3", Dano.critico("1d8+3"));
        assertEquals("4d6+2d4+1", Dano.critico("2d6+1d4+1"));
    }

    @Test
    void osDadosAMaisSaoIguaisAoPrimeiro() {
        assertEquals("3d12+3", Dano.comMaisDados("2d12+3", 1));
    }

    @Test
    void danoSemDadoEhSoUmNumero() {
        assertEquals("4", Dano.somar("1", 3));
        assertEquals("1", Dano.critico("1"));
        assertEquals("1", Dano.comMaisDados("1", 2));
    }

    @Test
    void recusaOQueNaoDaParaRolar() {
        assertThrows(IllegalArgumentException.class, () -> Dano.conferir("muito"));
        assertThrows(IllegalArgumentException.class, () -> Dano.conferir("1d8 cortante"));
    }
}
