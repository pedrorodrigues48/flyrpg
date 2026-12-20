package br.com.flyrpg.regras.dnd5e;

import static br.com.flyrpg.regras.dnd5e.EstadoDeCarga.ACIMA_DA_CAPACIDADE;
import static br.com.flyrpg.regras.dnd5e.EstadoDeCarga.LIVRE;
import static br.com.flyrpg.regras.dnd5e.EstadoDeCarga.MUITO_SOBRECARREGADO;
import static br.com.flyrpg.regras.dnd5e.EstadoDeCarga.PESADO_DEMAIS;
import static br.com.flyrpg.regras.dnd5e.EstadoDeCarga.SOBRECARREGADO;
import static br.com.flyrpg.regras.dnd5e.Tamanho.MEDIO;
import static br.com.flyrpg.regras.dnd5e.Tamanho.PEQUENO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CargaTest {

    @Nested
    class RegraBase {

        @Test
        void capacidadeEhForcaVezes15() {
            Carga carga = Carga.de(15, MEDIO, 0, false);

            assertEquals(225, carga.capacidadeEmLibras());
            assertEquals(450, carga.limiteDeEmpurrar());
        }

        @Test
        void pequenoCarregaIgualAoMedio() {
            assertEquals(225, Carga.de(15, PEQUENO, 0, false).capacidadeEmLibras());
        }

        @ParameterizedTest(name = "FOR 15 com {0} lb: {1}")
        @CsvSource({"0, LIVRE", "120, LIVRE", "225, LIVRE", "225.25, ACIMA_DA_CAPACIDADE",
                "450, ACIMA_DA_CAPACIDADE", "451, PESADO_DEMAIS"})
        void estadoPeloPeso(double peso, EstadoDeCarga esperado) {
            assertEquals(esperado, Carga.de(15, MEDIO, peso, false).estado());
        }

        @Test
        void acimaDaCapacidadeAndaSo5Pes() {
            Carga carga = Carga.de(15, MEDIO, 300, false);

            assertEquals(5, carga.deslocamentoCom(30));
            assertEquals(0, carga.cabeAinda());
        }

        @Test
        void pesadoDemaisNaoAnda() {
            assertEquals(0, Carga.de(15, MEDIO, 500, false).deslocamentoCom(30));
        }

        @Test
        void livreNaoMudaNada() {
            Carga carga = Carga.de(15, MEDIO, 100, false);

            assertEquals(30, carga.deslocamentoCom(30));
            assertFalse(carga.desvantagem());
            assertEquals(125, carga.cabeAinda());
        }

        @Test
        void pesoNegativoNaoExiste() {
            assertThrows(IllegalArgumentException.class, () -> Carga.de(15, MEDIO, -1, false));
        }
    }

    @Nested
    class RegraVariante {

        @ParameterizedTest(name = "FOR 10 com {0} lb: {1}")
        @CsvSource({"50, LIVRE", "50.5, SOBRECARREGADO", "100, SOBRECARREGADO",
                "101, MUITO_SOBRECARREGADO", "150, MUITO_SOBRECARREGADO", "151, ACIMA_DA_CAPACIDADE"})
        void estadoPeloPeso(double peso, EstadoDeCarga esperado) {
            assertEquals(esperado, Carga.de(10, MEDIO, peso, true).estado());
        }

        @Test
        void sobrecarregadoPerde10Pes() {
            Carga carga = Carga.de(10, MEDIO, 60, true);

            assertEquals(SOBRECARREGADO, carga.estado());
            assertEquals(20, carga.deslocamentoCom(30));
            assertFalse(carga.desvantagem());
        }

        @Test
        void muitoSobrecarregadoPerde20PesEFicaComDesvantagem() {
            Carga carga = Carga.de(10, MEDIO, 120, true);

            assertEquals(MUITO_SOBRECARREGADO, carga.estado());
            assertEquals(10, carga.deslocamentoCom(30));
            assertTrue(carga.desvantagem());
        }

        @Test
        void deslocamentoNuncaFicaNegativo() {
            assertEquals(0, Carga.de(10, MEDIO, 120, true).deslocamentoCom(15));
        }

        @Test
        void semAVarianteOMesmoPesoNaoAtrapalha() {
            assertEquals(LIVRE, Carga.de(10, MEDIO, 120, false).estado());
        }

        @Test
        void acimaDaCapacidadeValeNasDuasRegras() {
            assertEquals(ACIMA_DA_CAPACIDADE, Carga.de(10, MEDIO, 200, true).estado());
            assertEquals(PESADO_DEMAIS, Carga.de(10, MEDIO, 301, true).estado());
        }
    }
}
