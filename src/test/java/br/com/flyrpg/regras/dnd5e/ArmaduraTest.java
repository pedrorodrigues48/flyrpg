package br.com.flyrpg.regras.dnd5e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import br.com.flyrpg.regras.dnd5e.srd.Armaduras;

class ArmaduraTest {

    @Test
    void armaduraLeveSomaTodaADestreza() {
        assertEquals(16, Armaduras.COURO_BATIDO.caCom(4));
        assertEquals(10, Armaduras.COURO.caCom(-1));
    }

    @Test
    void armaduraMediaSomaNoMaximoMaisDois() {
        assertEquals(16, Armaduras.PEITORAL.caCom(4));
        assertEquals(15, Armaduras.PEITORAL.caCom(1));
        assertEquals(13, Armaduras.PEITORAL.caCom(-1));
    }

    @Test
    void armaduraPesadaIgnoraADestreza() {
        assertEquals(18, Armaduras.PLACAS.caCom(4));
        assertEquals(18, Armaduras.PLACAS.caCom(-1));
    }

    @Test
    void escudoNaoEhArmaduraDeCorpo() {
        assertThrows(IllegalStateException.class, () -> Armaduras.ESCUDO_SIMPLES.caCom(0));
    }
}
