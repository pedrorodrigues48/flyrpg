package br.com.flyrpg.regras.dnd5e;

import static br.com.flyrpg.dados.Modo.DESVANTAGEM;
import static br.com.flyrpg.dados.Modo.NORMAL;
import static br.com.flyrpg.dados.Modo.VANTAGEM;
import static br.com.flyrpg.regras.dnd5e.Condicao.AGARRADO;
import static br.com.flyrpg.regras.dnd5e.Condicao.AMEDRONTADO;
import static br.com.flyrpg.regras.dnd5e.Condicao.CAIDO;
import static br.com.flyrpg.regras.dnd5e.Condicao.CEGO;
import static br.com.flyrpg.regras.dnd5e.Condicao.CONTIDO;
import static br.com.flyrpg.regras.dnd5e.Condicao.INCAPACITADO;
import static br.com.flyrpg.regras.dnd5e.Condicao.INCONSCIENTE;
import static br.com.flyrpg.regras.dnd5e.Condicao.INVISIVEL;
import static br.com.flyrpg.regras.dnd5e.Condicao.PARALISADO;
import static br.com.flyrpg.regras.dnd5e.Condicao.ENVENENADO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import br.com.flyrpg.regras.dnd5e.srd.Conjuracoes;
import br.com.flyrpg.regras.dnd5e.srd.Magias;

class CondicoesTest {

    private static Condicoes com(Condicao... condicoes) {
        Condicoes resultado = Condicoes.NENHUMA;
        for (Condicao condicao : condicoes) {
            resultado = resultado.aplicar(condicao);
        }
        return resultado;
    }

    @Nested
    class AplicarERemover {

        @Test
        void aplicarERemover() {
            Condicoes envenenado = com(ENVENENADO);

            assertTrue(envenenado.tem(ENVENENADO));
            assertFalse(envenenado.remover(ENVENENADO).tem(ENVENENADO));
        }

        @Test
        void quemDesmaiaTambemCaiEContinuaCaidoAoAcordar() {
            Condicoes desmaiado = com(INCONSCIENTE);

            assertTrue(desmaiado.tem(CAIDO));
            assertTrue(desmaiado.remover(INCONSCIENTE).tem(CAIDO));
        }

        @Test
        void paralisadoJaEhIncapacitado() {
            Condicoes paralisado = com(PARALISADO);

            assertTrue(paralisado.tem(INCAPACITADO));
            assertFalse(paralisado.marcadas().contains(INCAPACITADO));
            assertFalse(paralisado.remover(PARALISADO).incapacitado());
        }

        @Test
        void exaustaoVaiDe0A6() {
            assertThrows(IllegalArgumentException.class, () -> Condicoes.NENHUMA.comExaustao(7));
            assertEquals(0, Condicoes.NENHUMA.menosUmaExaustao().exaustao());
            assertTrue(Condicoes.NENHUMA.comExaustao(6).morto());
        }
    }

    @Nested
    class Efeitos {

        @Test
        void envenenadoTemDesvantagemEmAtaquesETestes() {
            Condicoes envenenado = com(ENVENENADO);

            assertEquals(DESVANTAGEM, envenenado.modoDeAtaque());
            assertEquals(DESVANTAGEM, envenenado.modoDeTeste());
        }

        @Test
        void vantagemEDesvantagemSeAnulam() {
            Condicoes invisivelMasCego = com(INVISIVEL, CEGO);

            assertEquals(NORMAL, invisivelMasCego.modoDeAtaque());
        }

        @Test
        void duasDesvantagensContinuamSendoUmaSo() {
            assertEquals(DESVANTAGEM, com(CEGO, ENVENENADO, AMEDRONTADO).modoDeAtaque());
        }

        @Test
        void invisivelAtacaComVantagemEEhAtacadoComDesvantagem() {
            Condicoes invisivel = com(INVISIVEL);

            assertEquals(VANTAGEM, invisivel.modoDeAtaque());
            assertEquals(DESVANTAGEM, invisivel.modoDosAtaquesContra(true));
        }

        @Test
        void caidoDependeDaDistanciaDoAtacante() {
            Condicoes caido = com(CAIDO);

            assertEquals(VANTAGEM, caido.modoDosAtaquesContra(true));
            assertEquals(DESVANTAGEM, caido.modoDosAtaquesContra(false));
        }

        @Test
        void agarradoEContidoNaoAndam() {
            assertEquals(0, com(AGARRADO).deslocamentoCom(30));
            assertEquals(0, com(CONTIDO).deslocamentoCom(30));
            assertEquals(30, com(ENVENENADO).deslocamentoCom(30));
        }

        @Test
        void contidoTemDesvantagemSoNaSalvaguardaDeDestreza() {
            Condicoes contido = com(CONTIDO);

            assertEquals(DESVANTAGEM, contido.modoDeSalvaguarda(Atributo.DESTREZA));
            assertEquals(NORMAL, contido.modoDeSalvaguarda(Atributo.FORCA));
        }

        @Test
        void paralisadoFalhaEmForcaEDestrezaMasNaoEmSabedoria() {
            Condicoes paralisado = com(PARALISADO);

            assertTrue(paralisado.falhaAutomaticaNaSalvaguarda(Atributo.FORCA));
            assertTrue(paralisado.falhaAutomaticaNaSalvaguarda(Atributo.DESTREZA));
            assertFalse(paralisado.falhaAutomaticaNaSalvaguarda(Atributo.SABEDORIA));
        }

        @Test
        void acertoDePertoEmQuemEstaInconscienteEhCritico() {
            assertTrue(com(INCONSCIENTE).acertoDePertoViraCritico());
            assertFalse(com(CAIDO).acertoDePertoViraCritico());
        }
    }

    @Nested
    class Exaustao {

        @Test
        void nivel1DaDesvantagemEmTestes() {
            Condicoes cansado = Condicoes.NENHUMA.comExaustao(1);

            assertEquals(DESVANTAGEM, cansado.modoDeTeste());
            assertEquals(NORMAL, cansado.modoDeAtaque());
        }

        @Test
        void nivel2CortaODeslocamentoPelaMetade() {
            assertEquals(15, Condicoes.NENHUMA.comExaustao(2).deslocamentoCom(30));
        }

        @Test
        void nivel3DaDesvantagemEmAtaquesESalvaguardas() {
            Condicoes exausto = Condicoes.NENHUMA.comExaustao(3);

            assertEquals(DESVANTAGEM, exausto.modoDeAtaque());
            assertEquals(DESVANTAGEM, exausto.modoDeSalvaguarda(Atributo.SABEDORIA));
        }

        @Test
        void nivel4CortaOPvMaximoPelaMetade() {
            assertEquals(12, Condicoes.NENHUMA.comExaustao(4).pvMaximoCom(24));
            assertEquals(24, Condicoes.NENHUMA.comExaustao(3).pvMaximoCom(24));
        }

        @Test
        void nivel5ZeraODeslocamento() {
            assertEquals(0, Condicoes.NENHUMA.comExaustao(5).deslocamentoCom(30));
        }
    }

    @Nested
    class ComConcentracao {

        private MagiasDoPersonagem abencoando() {
            Atributos sabia = new Atributos(10, 10, 14, 10, 16, 10);
            return new Conjurador(Magias::porCodigo)
                    .escolher(Conjuracoes.CLERIGO, 1, sabia, Set.of(), Set.of("bencao"))
                    .comConcentracaoEm("bencao");
        }

        @Test
        void ficarIncapacitadoDerrubaAConcentracao() {
            MagiasDoPersonagem depois = Concentracao.aposCondicoes(abencoando(), com(PARALISADO));

            assertTrue(depois.concentracao().isEmpty());
        }

        @Test
        void outrasCondicoesNaoDerrubam() {
            MagiasDoPersonagem antes = abencoando();

            assertSame(antes, Concentracao.aposCondicoes(antes, com(ENVENENADO, CAIDO)));
        }
    }
}
