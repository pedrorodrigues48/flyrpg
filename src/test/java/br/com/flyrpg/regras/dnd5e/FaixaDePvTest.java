package br.com.flyrpg.regras.dnd5e;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class FaixaDePvTest {

    private static FaixaDePv com(int atual) {
        return FaixaDePv.de(new PontosDeVida(atual, 0, 0, 0, false), 20);
    }

    @Test
    void acimaDaMetadeEstaBem() {
        assertEquals(FaixaDePv.CHEIO, com(20));
        assertEquals(FaixaDePv.CHEIO, com(11));
    }

    @Test
    void naMetadeJaEstaFerido() {
        assertEquals(FaixaDePv.BAIXO, com(10));
        assertEquals(FaixaDePv.BAIXO, com(6));
    }

    @Test
    void comUmQuartoEstaMuitoFerido() {
        assertEquals(FaixaDePv.CRITICO, com(5));
        assertEquals(FaixaDePv.CRITICO, com(1));
    }

    @Test
    void aZeroEstaCaidoEMortoEOutraCoisa() {
        assertEquals(FaixaDePv.CAIDO, com(0));
        assertEquals(FaixaDePv.MORTO, FaixaDePv.de(new PontosDeVida(0, 0, 0, 0, true), 20));
    }

    @Test
    void osTemporariosNaoMudamAFaixa() {
        assertEquals(FaixaDePv.CRITICO, FaixaDePv.de(new PontosDeVida(5, 30, 0, 0, false), 20));
    }
}
