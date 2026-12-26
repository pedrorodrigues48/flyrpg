package br.com.flyrpg.inicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.com.flyrpg.regras.Sistema;
import org.junit.jupiter.api.Test;

class NomesDosSistemasTest {

    @Test
    void semConfiguracaoOSistemaSeChamaOpComAVersao() {
        assertEquals("OP 1.3", new NomesDosSistemas(null).de(Sistema.OP));
        assertEquals("OP 1.3", new NomesDosSistemas("  ").de(Sistema.OP));
    }

    @Test
    void aConfiguracaoTrocaSoONomeDoOp() {
        var nomes = new NomesDosSistemas("Investigação");
        assertEquals("Investigação 1.3", nomes.de(Sistema.OP));
        assertEquals("D&D 5e", nomes.de(Sistema.DND_5E));
    }

    @Test
    void aVersaoNaoSeRepete() {
        assertEquals("OP 1.3", new NomesDosSistemas("OP 1.3").de(Sistema.OP));
        assertEquals("Investigação 1.3", new NomesDosSistemas(" Investigação 1.3 ").de(Sistema.OP));
    }
}
