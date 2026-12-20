package br.com.flyrpg.regras.dnd5e;

import static br.com.flyrpg.regras.dnd5e.Atributo.CONSTITUICAO;
import static br.com.flyrpg.regras.dnd5e.Atributo.DESTREZA;
import static br.com.flyrpg.regras.dnd5e.Atributo.FORCA;
import static br.com.flyrpg.regras.dnd5e.Atributo.INTELIGENCIA;
import static br.com.flyrpg.regras.dnd5e.Pericia.ARCANISMO;
import static br.com.flyrpg.regras.dnd5e.Pericia.ATLETISMO;
import static br.com.flyrpg.regras.dnd5e.Pericia.FURTIVIDADE;
import static br.com.flyrpg.regras.dnd5e.Pericia.INTUICAO;
import static br.com.flyrpg.regras.dnd5e.Pericia.PERCEPCAO;
import static br.com.flyrpg.regras.dnd5e.Pericia.RELIGIAO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import br.com.flyrpg.regras.dnd5e.srd.Armaduras;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Racas;

class CalculadoraDeFichaTest {

    private final CalculadoraDeFicha calculadora = new CalculadoraDeFicha();

    /** Thorin recém-criado: anão da colina, guerreiro, acólito. FOR 15, DES 10, CON 16, INT 8, SAB 14, CAR 12. */
    private DadosDaFicha thorin() {
        PersonagemCriado criado = new CriadorDePersonagem().criar(new PedidoDeCriacao(
                "Thorin", "anao-da-colina", "guerreiro", "acolito",
                MetodoDeAtributos.VALORES_PADRAO, new Atributos(15, 10, 14, 8, 13, 12), List.of(),
                Set.of(ATLETISMO, PERCEPCAO), Set.of(), Set.of()));
        return DadosDaFicha.de(criado);
    }

    private DadosDaFicha semArmadura(Raca raca, Classe classe, int nivel, Atributos atributos, int pvBase) {
        return new DadosDaFicha(raca, classe, nivel, atributos, Set.of(), Set.of(),
                classe.salvaguardas(), pvBase, null, false);
    }

    @Nested
    class PericiasESalvaguardas {

        @Test
        void periciaComProficienciaSomaOBonus() {
            Ficha ficha = calculadora.calcular(thorin());

            assertEquals(2, ficha.bonusDeProficiencia());
            assertEquals(4, ficha.pericia(ATLETISMO));
            assertEquals(4, ficha.pericia(PERCEPCAO));
            assertEquals(4, ficha.pericia(INTUICAO));
            assertEquals(1, ficha.pericia(RELIGIAO));
        }

        @Test
        void periciaSemProficienciaEhSoOModificador() {
            Ficha ficha = calculadora.calcular(thorin());

            assertEquals(0, ficha.pericia(FURTIVIDADE));
            assertEquals(-1, ficha.pericia(ARCANISMO));
            assertFalse(ficha.pericias().get(ARCANISMO).proficiente());
        }

        @Test
        void especializacaoDobraAProficiencia() {
            DadosDaFicha ladino = new DadosDaFicha(Racas.HALFLING_PES_LEVES, Classes.LADINO, 1,
                    new Atributos(8, 16, 12, 14, 10, 13), Set.of(FURTIVIDADE), Set.of(FURTIVIDADE),
                    Classes.LADINO.salvaguardas(), 8, null, false);

            Ficha ficha = calculadora.calcular(ladino);

            assertEquals(7, ficha.pericia(FURTIVIDADE));
            assertTrue(ficha.pericias().get(FURTIVIDADE).especialista());
        }

        @Test
        void salvaguardaDaClasseSomaProficiencia() {
            Ficha ficha = calculadora.calcular(thorin());

            assertEquals(4, ficha.salvaguarda(FORCA));
            assertEquals(5, ficha.salvaguarda(CONSTITUICAO));
            assertEquals(0, ficha.salvaguarda(DESTREZA));
            assertEquals(-1, ficha.salvaguarda(INTELIGENCIA));
        }

        @Test
        void percepcaoPassivaEh10MaisPercepcao() {
            assertEquals(14, calculadora.calcular(thorin()).percepcaoPassiva());
        }

        @Test
        void iniciativaEhOModificadorDeDestreza() {
            assertEquals(0, calculadora.calcular(thorin()).iniciativa());
        }
    }

    @Nested
    class ClasseDeArmadura {

        @Test
        void semArmaduraEh10MaisDestreza() {
            assertEquals(10, calculadora.calcular(thorin()).classeDeArmadura());
        }

        @Test
        void armaduraEEscudoSomam() {
            DadosDaFicha armado = thorin().vestindo(Armaduras.COTA_DE_MALHA, true);

            assertEquals(18, calculadora.calcular(armado).classeDeArmadura());
        }

        @Test
        void barbaroSemArmaduraSomaConstituicao() {
            DadosDaFicha barbaro = semArmadura(Racas.MEIO_ORC, Classes.BARBARO, 1,
                    new Atributos(17, 14, 16, 8, 10, 10), 12);

            assertEquals(15, calculadora.calcular(barbaro).classeDeArmadura());
            assertEquals(17, calculadora.calcular(barbaro.vestindo(null, true)).classeDeArmadura());
        }

        @Test
        void mongeSemArmaduraSomaSabedoriaMasPerdeIssoComEscudo() {
            DadosDaFicha monge = semArmadura(Racas.HUMANO, Classes.MONGE, 1,
                    new Atributos(10, 16, 12, 10, 16, 8), 8);

            assertEquals(16, calculadora.calcular(monge).classeDeArmadura());
            assertEquals(15, calculadora.calcular(monge.vestindo(null, true)).classeDeArmadura());
        }

        @Test
        void armaduraQueAtrapalhaFurtividadeApareceNaFicha() {
            Ficha ficha = calculadora.calcular(thorin().vestindo(Armaduras.BRUNEA, false));

            assertTrue(ficha.desvantagemEmFurtividade());
            assertFalse(calculadora.calcular(thorin()).desvantagemEmFurtividade());
        }
    }

    @Nested
    class PontosDeVida {

        @Test
        void nivel1EhDadoCheioMaisConMaisExtraDoAnao() {
            assertEquals(14, calculadora.calcular(thorin()).pvMaximo());
        }

        @Test
        void nivel5MultiplicaConPorNivel() {
            DadosDaFicha guerreiro5 = new DadosDaFicha(Racas.HUMANO, Classes.GUERREIRO, 5,
                    new Atributos(16, 10, 14, 10, 10, 10), Set.of(), Set.of(),
                    Classes.GUERREIRO.salvaguardas(), 34, null, false);

            Ficha ficha = calculadora.calcular(guerreiro5);

            assertEquals(44, ficha.pvMaximo());
            assertEquals(3, ficha.bonusDeProficiencia());
        }

        @Test
        void ganhaPeloMenosUmPvPorNivel() {
            DadosDaFicha fragil = semArmadura(Racas.HUMANO, Classes.FEITICEIRO, 2,
                    new Atributos(10, 10, 1, 10, 10, 10), 7);

            assertEquals(2, calculadora.calcular(fragil).pvMaximo());
        }
    }

    @Nested
    class Deslocamento {

        @Test
        void vemDaRaca() {
            assertEquals(25, calculadora.calcular(thorin()).deslocamento());
        }

        @Test
        void armaduraPesadaSemForcaTiraDez() {
            DadosDaFicha humano = semArmadura(Racas.HUMANO, Classes.GUERREIRO, 1,
                    new Atributos(13, 10, 14, 10, 10, 10), 10).vestindo(Armaduras.PLACAS, false);

            assertEquals(20, calculadora.calcular(humano).deslocamento());
        }

        @Test
        void anaoNaoPerdeDeslocamentoComArmaduraPesada() {
            DadosDaFicha anao = semArmadura(Racas.ANAO_DA_COLINA, Classes.GUERREIRO, 1,
                    new Atributos(13, 10, 14, 10, 10, 10), 10).vestindo(Armaduras.PLACAS, false);

            assertEquals(25, calculadora.calcular(anao).deslocamento());
        }
    }

    @Nested
    class Conferencias {

        @Test
        void especializacaoSemProficienciaEhRecusada() {
            assertThrows(IllegalArgumentException.class, () -> new DadosDaFicha(
                    Racas.HUMANO, Classes.LADINO, 1, new Atributos(10, 10, 10, 10, 10, 10),
                    Set.of(), Set.of(FURTIVIDADE), Classes.LADINO.salvaguardas(), 8, null, false));
        }

        @Test
        void escudoNoLugarDaArmaduraEhRecusado() {
            assertThrows(IllegalArgumentException.class,
                    () -> thorin().vestindo(Armaduras.ESCUDO_SIMPLES, false));
        }

        @Test
        void nivelForaDe1a20EhRecusado() {
            assertThrows(IllegalArgumentException.class, () -> semArmadura(Racas.HUMANO, Classes.MAGO, 21,
                    new Atributos(10, 10, 10, 10, 10, 10), 6));
        }
    }
}
