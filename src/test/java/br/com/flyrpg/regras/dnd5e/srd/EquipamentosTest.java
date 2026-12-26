package br.com.flyrpg.regras.dnd5e.srd;

import br.com.flyrpg.SrdDeTeste;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import br.com.flyrpg.regras.dnd5e.Armadura;
import br.com.flyrpg.regras.dnd5e.CategoriaDeItem;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.Moeda;
import br.com.flyrpg.regras.dnd5e.Preco;

class EquipamentosTest {

    @Test
    void temOsEquipamentosDoCatalogo() {
        assertEquals(24, Equipamentos.todos().size());
    }

    @Test
    void codigosNaoRepetemNemComAsArmaduras() {
        // No inventário, item e armadura dividem o mesmo espaço de códigos
        Set<String> codigos = new HashSet<>();
        for (Item item : Equipamentos.todos()) {
            assertTrue(codigos.add(item.codigo()), "repetido: " + item.codigo());
        }
        for (Armadura armadura : Armaduras.todas()) {
            assertTrue(codigos.add(armadura.codigo()), "repetido: " + armadura.codigo());
        }
        SrdDeTeste.catalogo("armas").forEach(arma -> assertTrue(codigos.add(arma.codigo()), "repetido: " + arma.codigo()));
    }

    @Test
    void cordaDeSedaComoNoSrd() {
        Item corda = Equipamentos.porCodigo("corda-de-seda").orElseThrow();

        assertEquals(CategoriaDeItem.EQUIPAMENTO, corda.categoria());
        assertEquals(5, corda.pesoEmLibras());
        assertEquals(Preco.de(10, Moeda.PO), corda.preco());
    }

    @Test
    void codigoQueNaoExisteVemVazio() {
        assertTrue(Equipamentos.porCodigo("sabre-de-luz").isEmpty());
    }
}
