package br.com.flyrpg.regras.dnd5e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Conjuracoes;

class ConjuracaoTest {

    /** INT 16 (+3), SAB 14 (+2), CAR 12 (+1). */
    private final Atributos atributos = new Atributos(10, 14, 12, 16, 14, 12);

    @Test
    void cdEAtaqueDoMagoNoNivel1() {
        assertEquals(13, Conjuracoes.MAGO.cd(1, atributos));            // 8 + 2 + 3
        assertEquals(5, Conjuracoes.MAGO.bonusDeAtaque(1, atributos));  // 2 + 3
    }

    @Test
    void cdSobeComAProficiencia() {
        assertEquals(14, Conjuracoes.MAGO.cd(5, atributos));            // 8 + 3 + 3
    }

    @Test
    void cadaClasseUsaOProprioAtributo() {
        assertEquals(12, Conjuracoes.CLERIGO.cd(1, atributos));         // SAB +2
        assertEquals(11, Conjuracoes.BARDO.cd(1, atributos));           // CAR +1
    }

    @Test
    void magoPreparaModificadorMaisNivel() {
        assertEquals(4, Conjuracoes.MAGO.limiteDeMagias(1, atributos));   // 3 + 1
        assertEquals(8, Conjuracoes.MAGO.limiteDeMagias(5, atributos));   // 3 + 5
    }

    @Test
    void preparaPeloMenosUma() {
        Atributos burro = atributos.com(Atributo.INTELIGENCIA, 6);        // -2

        assertEquals(1, Conjuracoes.MAGO.limiteDeMagias(1, burro));
    }

    @Test
    void paladinoPreparaComMetadeDoNivelEComecaNo2() {
        assertEquals(0, Conjuracoes.PALADINO.limiteDeMagias(1, atributos));
        assertEquals(2, Conjuracoes.PALADINO.limiteDeMagias(2, atributos));  // CAR 1 + 2/2
        assertEquals(3, Conjuracoes.PALADINO.limiteDeMagias(5, atributos));  // CAR 1 + 5/2
    }

    @Test
    void quemConheceSegueATabelaSemOAtributo() {
        assertEquals(4, Conjuracoes.BARDO.limiteDeMagias(1, atributos));
        assertEquals(22, Conjuracoes.BARDO.limiteDeMagias(20, atributos));
        assertEquals(2, Conjuracoes.FEITICEIRO.limiteDeMagias(1, atributos));
        assertEquals(0, Conjuracoes.PATRULHEIRO.limiteDeMagias(1, atributos));
    }

    @Test
    void truquesCrescemNos4E10() {
        assertEquals(3, Conjuracoes.MAGO.truquesNo(3));
        assertEquals(4, Conjuracoes.MAGO.truquesNo(4));
        assertEquals(5, Conjuracoes.MAGO.truquesNo(10));
        assertEquals(6, Conjuracoes.FEITICEIRO.truquesNo(20));
        assertEquals(0, Conjuracoes.PALADINO.truquesNo(20));
    }

    @Test
    void soAlgumasClassesConjuramRituais() {
        assertTrue(Conjuracoes.MAGO.conjuraRituais());
        assertTrue(Conjuracoes.BARDO.conjuraRituais());
        assertFalse(Conjuracoes.FEITICEIRO.conjuraRituais());
        assertFalse(Conjuracoes.BRUXO.conjuraRituais());
    }

    @Test
    void guerreiroNaoConjura() {
        assertTrue(Conjuracoes.da(Classes.GUERREIRO).isEmpty());
        assertTrue(Conjuracoes.da(Classes.LADINO).isEmpty());
        assertEquals(Conjuracoes.MAGO, Conjuracoes.da(Classes.MAGO).orElseThrow());
    }

    @Test
    void oitoClassesConjuramECadaUmaExisteNoCatalogo() {
        assertEquals(8, Conjuracoes.todas().size());
        for (Conjuracao conjuracao : Conjuracoes.todas()) {
            assertTrue(Classes.porCodigo(conjuracao.codigoDaClasse()).isPresent(), conjuracao.codigoDaClasse());
        }
    }

    @Test
    void tabelaComTamanhoErradoEhRecusada() {
        assertThrows(IllegalArgumentException.class, () -> new Conjuracao("x", TipoDeConjurador.COMPLETO,
                Atributo.INTELIGENCIA, true, false, List.of(1, 2, 3), List.of()));
    }
}
