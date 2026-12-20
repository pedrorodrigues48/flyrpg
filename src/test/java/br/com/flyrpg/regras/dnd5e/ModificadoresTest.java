package br.com.flyrpg.regras.dnd5e;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ModificadoresTest {

    @ParameterizedTest(name = "valor {0} dá modificador {1}")
    @CsvSource({
            "1, -5",
            "3, -4",
            "8, -1",
            "9, -1",
            "10, 0",
            "11, 0",
            "12, 1",
            "15, 2",
            "18, 4",
            "20, 5",
            "30, 10"
    })
    void modificadorEhValorMenos10DivididoPor2ArredondadoPraBaixo(int valor, int esperado) {
        assertEquals(esperado, Modificadores.de(valor));
    }

    @ParameterizedTest(name = "valor {0} é recusado")
    @ValueSource(ints = {-1, 0, 31})
    void valorForaDe1a30EhRecusado(int valor) {
        assertThrows(IllegalArgumentException.class, () -> Modificadores.de(valor));
    }
}
