package br.com.flyrpg.regras.dnd5e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.flyrpg.regras.RegraVioladaException;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PontosDeVidaTest {

    private static final int MAXIMO = 20;

    private final PontosDeVida cheio = PontosDeVida.cheios(MAXIMO);

    private PontosDeVida caido() {
        return cheio.sofrerDano(MAXIMO, MAXIMO, false);
    }

    @Nested
    class Dano {

        @Test
        void danoTiraDoPvAtual() {
            assertEquals(13, cheio.sofrerDano(7, MAXIMO, false).atual());
        }

        @Test
        void temporariosAbsorvemPrimeiro() {
            PontosDeVida pv = cheio.ganharTemporarios(5).sofrerDano(8, MAXIMO, false);

            assertEquals(0, pv.temporarios());
            assertEquals(17, pv.atual());
        }

        @Test
        void temporariosNaoSeSomam() {
            assertEquals(8, cheio.ganharTemporarios(5).ganharTemporarios(8).ganharTemporarios(3).temporarios());
        }

        @Test
        void perderTemporariosTiraSoDosTemporarios() {
            PontosDeVida pv = cheio.ganharTemporarios(8).perderTemporarios(3);

            assertEquals(5, pv.temporarios());
            assertEquals(MAXIMO, pv.atual());
        }

        @Test
        void perderMaisTemporariosDoQueTemZeraSemTocarNoPv() {
            PontosDeVida pv = cheio.ganharTemporarios(4).perderTemporarios(10);

            assertEquals(0, pv.temporarios());
            assertEquals(MAXIMO, pv.atual());
        }

        @Test
        void perderTemporariosNegativosNaoExiste() {
            assertThrows(IllegalArgumentException.class, () -> cheio.perderTemporarios(-1));
        }

        @Test
        void chegarA0DeixaCaidoENaoNegativo() {
            PontosDeVida pv = cheio.sofrerDano(25, MAXIMO, false);

            assertEquals(0, pv.atual());
            assertTrue(pv.caido());
            assertFalse(pv.morto());
        }

        @Test
        void danoMassivoMataNaHora() {
            PontosDeVida pv = cheio.sofrerDano(40, MAXIMO, false);   // sobram 20 depois de zerar: igual ao máximo

            assertTrue(pv.morto());
        }

        @Test
        void danoEmQuemEstaCaidoContaComoFalha() {
            assertEquals(1, caido().sofrerDano(3, MAXIMO, false).falhas());
            assertEquals(2, caido().sofrerDano(3, MAXIMO, true).falhas());
        }

        @Test
        void danoNegativoNaoEhCura() {
            assertThrows(IllegalArgumentException.class, () -> cheio.sofrerDano(-5, MAXIMO, false));
        }
    }

    @Nested
    class Cura {

        @Test
        void curaNaoPassaDoMaximo() {
            assertEquals(MAXIMO, cheio.sofrerDano(5, MAXIMO, false).curar(50, MAXIMO).atual());
        }

        @Test
        void curarQuemEstaCaidoAcordaEZeraOsTestes() {
            PontosDeVida pv = caido().testeContraMorte(5).testeContraMorte(15).curar(4, MAXIMO);

            assertEquals(4, pv.atual());
            assertEquals(0, pv.sucessos());
            assertEquals(0, pv.falhas());
        }

        @Test
        void mortoNaoSeCura() {
            PontosDeVida morto = cheio.sofrerDano(40, MAXIMO, false);

            assertThrows(RegraVioladaException.class, () -> morto.curar(10, MAXIMO));
        }
    }

    @Nested
    class TestesContraAMorte {

        @Test
        void dezOuMaisEhSucesso() {
            PontosDeVida pv = caido().testeContraMorte(10);

            assertEquals(1, pv.sucessos());
            assertEquals(0, pv.falhas());
        }

        @Test
        void tresSucessosEstabiliza() {
            PontosDeVida pv = caido().testeContraMorte(12).testeContraMorte(15).testeContraMorte(10);

            assertTrue(pv.estavel());
            assertEquals(0, pv.atual());
            assertThrows(RegraVioladaException.class, () -> pv.testeContraMorte(10));
        }

        @Test
        void tresFalhasMata() {
            PontosDeVida pv = caido().testeContraMorte(9).testeContraMorte(2).testeContraMorte(5);

            assertTrue(pv.morto());
        }

        @Test
        void umNaturalSaoDuasFalhas() {
            assertEquals(2, caido().testeContraMorte(1).falhas());
            assertTrue(caido().testeContraMorte(4).testeContraMorte(1).morto());
        }

        @Test
        void vinteNaturalVoltaCom1Pv() {
            PontosDeVida pv = caido().testeContraMorte(3).testeContraMorte(20);

            assertEquals(1, pv.atual());
            assertFalse(pv.caido());
            assertEquals(0, pv.falhas());
        }

        @Test
        void quemEstaDePeNaoRola() {
            assertThrows(RegraVioladaException.class, () -> cheio.testeContraMorte(10));
        }

        @Test
        void estabilizarParaOsTestes() {
            assertTrue(caido().testeContraMorte(4).estabilizar().estavel());
        }

        @Test
        void d20ForaDe1A20NaoExiste() {
            assertThrows(IllegalArgumentException.class, () -> caido().testeContraMorte(21));
        }
    }
}
