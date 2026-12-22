package br.com.flyrpg.comum.seguranca;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import org.junit.jupiter.api.Test;

class PropriedadesDoTokenTest {

    private static final Duration DIA = Duration.ofHours(8);

    @Test
    void semSegredoSorteiaUmDiferenteACadaVez() {
        String um = new PropriedadesDoToken("", DIA).segredo();
        String outro = new PropriedadesDoToken(null, DIA).segredo();

        assertTrue(um.length() >= 32);
        assertNotEquals(um, outro);
    }

    @Test
    void comSegredoUsaOQueVeio() {
        String segredo = "x".repeat(40);
        assertEquals(segredo, new PropriedadesDoToken(segredo, DIA).segredo());
    }
}
