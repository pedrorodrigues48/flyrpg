package br.com.flyrpg.inicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.com.flyrpg.regras.Sistema;
import org.junit.jupiter.api.Test;

class NomesDosSistemasTest {

    @Test
    void semConfiguracaoOSistemaSeChamaOp() {
        assertEquals("OP", new NomesDosSistemas(null).de(Sistema.OP));
        assertEquals("OP", new NomesDosSistemas("  ").de(Sistema.OP));
    }

    @Test
    void aConfiguracaoTrocaSoONomeDoOp() {
        var nomes = new NomesDosSistemas("Investigação");
        assertEquals("Investigação", nomes.de(Sistema.OP));
        assertEquals("D&D 5e", nomes.de(Sistema.DND_5E));
    }
}
