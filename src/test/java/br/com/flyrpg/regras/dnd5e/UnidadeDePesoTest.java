package br.com.flyrpg.regras.dnd5e;

import static br.com.flyrpg.regras.dnd5e.UnidadeDePeso.KG;
import static br.com.flyrpg.regras.dnd5e.UnidadeDePeso.LB;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class UnidadeDePesoTest {

    @Test
    void umaLibraEhMeioQuilo() {
        assertEquals(27.5, KG.deLibras(55));    // cota de malha
        assertEquals(55.0, LB.deLibras(55));
    }

    @Test
    void oQueOJogadorDigitaViraLibras() {
        assertEquals(4.0, KG.paraLibras(2));
        assertEquals(2.0, LB.paraLibras(2));
    }

    @Test
    void idaEVoltaDaOMesmoValor() {
        for (double libras : new double[] {0, 0.25, 1, 7.5, 55, 225}) {
            assertEquals(libras, KG.paraLibras(KG.deLibras(libras)));
        }
    }

    @Test
    void formataComVirgulaESigla() {
        assertEquals("27,5 kg", KG.formatar(55));
        assertEquals("55 lb", LB.formatar(55));
        assertEquals("112,5 kg", KG.formatar(225));   // capacidade de FOR 15
        assertEquals("0,25 kg", KG.formatar(0.5));    // poção de cura
        assertEquals("0 kg", KG.formatar(0));
    }
}
