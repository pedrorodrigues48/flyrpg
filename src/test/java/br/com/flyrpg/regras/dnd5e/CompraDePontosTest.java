package br.com.flyrpg.regras.dnd5e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class CompraDePontosTest {

    @ParameterizedTest(name = "valor {0} custa {1}")
    @CsvSource({"8, 0", "9, 1", "10, 2", "11, 3", "12, 4", "13, 5", "14, 7", "15, 9"})
    void custoDeCadaValor(int valor, int custo) {
        assertEquals(custo, CompraDePontos.custo(valor));
    }

    @Test
    void tresQuinzesETresOitosGastamExatamente27() {
        Atributos atributos = new Atributos(15, 15, 15, 8, 8, 8);

        assertEquals(27, CompraDePontos.pontosGastos(atributos));
        assertTrue(CompraDePontos.conferir(atributos).isEmpty());
    }

    @Test
    void gastarMenosQue27EhPermitido() {
        assertTrue(CompraDePontos.conferir(new Atributos(10, 10, 10, 10, 10, 10)).isEmpty());
    }

    @Test
    void passarDe27EhRecusado() {
        List<String> erros = CompraDePontos.conferir(new Atributos(15, 15, 15, 9, 8, 8));

        assertEquals(List.of("Gastou 28 pontos, o máximo é 27"), erros);
    }

    @Test
    void valorForaDe8a15EhRecusado() {
        List<String> erros = CompraDePontos.conferir(new Atributos(16, 7, 10, 10, 10, 10));

        assertEquals(2, erros.size());
        assertThrows(IllegalArgumentException.class, () -> CompraDePontos.custo(16));
    }
}
