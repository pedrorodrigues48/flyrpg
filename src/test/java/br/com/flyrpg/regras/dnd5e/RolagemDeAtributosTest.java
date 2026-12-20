package br.com.flyrpg.regras.dnd5e;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.flyrpg.dados.FonteFixa;
import br.com.flyrpg.regras.dnd5e.RolagemDeAtributos.ValorRolado;

class RolagemDeAtributosTest {

    @Test
    void rolaQuatroD6EDescartaOMenor() {
        ValorRolado rolado = RolagemDeAtributos.rolarUm(new FonteFixa(6, 1, 4, 3));

        assertEquals(List.of(6, 1, 4, 3), rolado.dados());
        assertEquals(1, rolado.descartado());
        assertEquals(13, rolado.valor());
    }

    @Test
    void dadosIguaisDescartamSoUm() {
        ValorRolado rolado = RolagemDeAtributos.rolarUm(new FonteFixa(2, 2, 2, 5));

        assertEquals(9, rolado.valor());
    }

    @Test
    void geraSeisValores() {
        FonteFixa fonte = new FonteFixa(
                6, 6, 6, 1,
                5, 5, 5, 5,
                1, 1, 1, 1,
                4, 3, 2, 1,
                6, 5, 4, 3,
                2, 3, 4, 5);

        List<Integer> valores = RolagemDeAtributos.valores(RolagemDeAtributos.rolar(fonte));

        assertEquals(List.of(18, 15, 3, 9, 15, 12), valores);
    }
}
