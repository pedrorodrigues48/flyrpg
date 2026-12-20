package br.com.flyrpg.regras.dnd5e;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class DistribuicaoTest {

    @Test
    void valoresPadraoEmQualquerOrdemSaoAceitos() {
        Atributos atributos = new Atributos(8, 10, 12, 13, 14, 15);

        assertTrue(Distribuicao.conferir(ValoresPadrao.VALORES, atributos).isEmpty());
    }

    @Test
    void usarOMesmoValorDuasVezesEhRecusado() {
        Atributos doisQuinzes = new Atributos(15, 15, 13, 12, 10, 8);

        assertTrue(Distribuicao.conferir(ValoresPadrao.VALORES, doisQuinzes).isPresent());
    }

    @Test
    void valoresRoladosTambemPrecisamBater() {
        List<Integer> rolados = List.of(17, 9, 12, 12, 14, 6);

        assertTrue(Distribuicao.conferir(rolados, new Atributos(12, 17, 14, 6, 12, 9)).isEmpty());
        assertTrue(Distribuicao.conferir(rolados, new Atributos(17, 17, 14, 6, 12, 9)).isPresent());
    }
}
