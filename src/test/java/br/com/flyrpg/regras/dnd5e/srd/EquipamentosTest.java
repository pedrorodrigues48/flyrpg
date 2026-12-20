package br.com.flyrpg.regras.dnd5e.srd;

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
    void temOsEquipamentosEArmasDoCatalogo() {
        assertEquals(40, Equipamentos.todos().size());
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
    }

    @Test
    void espadaLongaComoNoSrd() {
        Item espada = Equipamentos.porCodigo("espada-longa").orElseThrow();

        assertEquals(CategoriaDeItem.ARMA, espada.categoria());
        assertEquals(3, espada.pesoEmLibras());
        assertEquals(Preco.de(15, Moeda.PO), espada.preco());
    }

    @Test
    void codigoQueNaoExisteVemVazio() {
        assertTrue(Equipamentos.porCodigo("sabre-de-luz").isEmpty());
    }
}
