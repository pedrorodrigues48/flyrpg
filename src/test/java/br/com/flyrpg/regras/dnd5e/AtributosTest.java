package br.com.flyrpg.regras.dnd5e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class AtributosTest {

    private final Atributos thorin = new Atributos(15, 10, 14, 8, 12, 13);

    @Test
    void cadaAtributoDaOProprioModificador() {
        assertEquals(2, thorin.modificador(Atributo.FORCA));
        assertEquals(0, thorin.modificador(Atributo.DESTREZA));
        assertEquals(2, thorin.modificador(Atributo.CONSTITUICAO));
        assertEquals(-1, thorin.modificador(Atributo.INTELIGENCIA));
        assertEquals(1, thorin.modificador(Atributo.SABEDORIA));
        assertEquals(1, thorin.modificador(Atributo.CARISMA));
    }

    @Test
    void somarBonusDevolveCopiaENaoMudaOOriginal() {
        Atributos comBonus = thorin.somar(Atributo.CONSTITUICAO, 2);

        assertEquals(16, comBonus.valor(Atributo.CONSTITUICAO));
        assertEquals(14, thorin.valor(Atributo.CONSTITUICAO));
        assertEquals(15, comBonus.valor(Atributo.FORCA));
    }

    @Test
    void valorForaDe1a30EhRecusado() {
        assertThrows(IllegalArgumentException.class,
                () -> new Atributos(31, 10, 10, 10, 10, 10));
        assertThrows(IllegalArgumentException.class,
                () -> thorin.com(Atributo.CARISMA, 0));
    }
}
