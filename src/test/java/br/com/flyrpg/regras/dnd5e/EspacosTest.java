package br.com.flyrpg.regras.dnd5e;

import static br.com.flyrpg.regras.dnd5e.TipoDeConjurador.COMPLETO;
import static br.com.flyrpg.regras.dnd5e.TipoDeConjurador.MEIO;
import static br.com.flyrpg.regras.dnd5e.TipoDeConjurador.PACTO;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class EspacosTest {

    @Nested
    class Tabelas {

        @Test
        void conjuradorCompletoNoNivel1Tem2EspacosDe1oCirculo() {
            assertEquals(Map.of(1, 2), TabelaDeEspacos.maximos(COMPLETO, 1));
        }

        @Test
        void conjuradorCompletoNoNivel5JaTem3oCirculo() {
            assertEquals(Map.of(1, 4, 2, 3, 3, 2), TabelaDeEspacos.maximos(COMPLETO, 5));
        }

        @Test
        void conjuradorCompletoNoNivel20() {
            assertEquals(Map.of(1, 4, 2, 3, 3, 3, 4, 3, 5, 3, 6, 2, 7, 2, 8, 1, 9, 1),
                    TabelaDeEspacos.maximos(COMPLETO, 20));
        }

        @Test
        void meioConjuradorNaoTemEspacoNoNivel1() {
            assertEquals(Map.of(), TabelaDeEspacos.maximos(MEIO, 1));
        }

        @Test
        void meioConjuradorUsaAMetadeDoNivelArredondadaPraCima() {
            assertEquals(Map.of(1, 2), TabelaDeEspacos.maximos(MEIO, 2));
            assertEquals(Map.of(1, 4, 2, 2), TabelaDeEspacos.maximos(MEIO, 5));
            assertEquals(Map.of(1, 4, 2, 3, 3, 3, 4, 3, 5, 2), TabelaDeEspacos.maximos(MEIO, 20));
        }

        @Test
        void bruxoTemPoucosEspacosDoMesmoCirculo() {
            assertEquals(Map.of(1, 1), TabelaDeEspacos.maximos(PACTO, 1));
            assertEquals(Map.of(3, 2), TabelaDeEspacos.maximos(PACTO, 5));
            assertEquals(Map.of(5, 3), TabelaDeEspacos.maximos(PACTO, 11));
            assertEquals(Map.of(5, 4), TabelaDeEspacos.maximos(PACTO, 17));
        }

        @Test
        void espacosNuncaDiminuemAoSubirDeNivel() {
            for (TipoDeConjurador tipo : List.of(COMPLETO, MEIO)) {
                for (int nivel = 2; nivel <= 20; nivel++) {
                    Map<Integer, Integer> antes = TabelaDeEspacos.maximos(tipo, nivel - 1);
                    Map<Integer, Integer> depois = TabelaDeEspacos.maximos(tipo, nivel);
                    for (int circulo = 1; circulo <= TabelaDeEspacos.CIRCULO_MAXIMO; circulo++) {
                        assertTrue(depois.getOrDefault(circulo, 0) >= antes.getOrDefault(circulo, 0),
                                tipo + " nível " + nivel + " círculo " + circulo);
                    }
                }
            }
        }

        @Test
        void recusaNivelForaDe1A20() {
            assertThrows(IllegalArgumentException.class, () -> TabelaDeEspacos.maximos(COMPLETO, 0));
            assertThrows(IllegalArgumentException.class, () -> TabelaDeEspacos.maximos(PACTO, 21));
        }
    }

    @Nested
    class GastarERecuperar {

        @Test
        void gastarTiraUmEspacoDoCirculo() {
            Espacos espacos = Espacos.cheios(COMPLETO, 3).gastar(1);

            assertEquals(3, espacos.disponiveisNo(1));
            assertEquals(2, espacos.disponiveisNo(2));
        }

        @Test
        void quandoAcabaNaoGastaMais() {
            Espacos espacos = Espacos.cheios(COMPLETO, 1).gastar(1).gastar(1);

            RegraVioladaException erro = assertThrows(RegraVioladaException.class, () -> espacos.gastar(1));
            assertEquals(List.of("Os espaços de 1º círculo acabaram"), erro.erros());
        }

        @Test
        void naoGastaCirculoQueNaoTem() {
            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> Espacos.cheios(COMPLETO, 1).gastar(2));

            assertEquals(List.of("Não tem espaço de magia de 2º círculo"), erro.erros());
        }

        @Test
        void recuperarEnchendoTudo() {
            Espacos espacos = Espacos.cheios(COMPLETO, 5).gastar(1).gastar(3).recuperarTodos();

            assertEquals(Espacos.cheios(COMPLETO, 5), espacos);
        }

        @Test
        void circuloMaisAlto() {
            assertEquals(3, Espacos.cheios(COMPLETO, 5).circuloMaisAlto());
            assertEquals(5, Espacos.cheios(PACTO, 9).circuloMaisAlto());
            assertEquals(0, Espacos.cheios(MEIO, 1).circuloMaisAlto());
        }

        @Test
        void soOsDoBruxoSaoDePacto() {
            assertTrue(Espacos.cheios(PACTO, 3).dePacto());
            assertFalse(Espacos.cheios(COMPLETO, 3).dePacto());
        }

        @Test
        void gastarNaoMudaOsEspacosDeAntes() {
            Espacos antes = Espacos.cheios(COMPLETO, 1);

            antes.gastar(1);

            assertEquals(2, antes.disponiveisNo(1));
        }
    }
}
