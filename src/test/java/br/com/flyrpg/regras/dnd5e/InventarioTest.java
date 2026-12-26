package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.SrdDeTeste;

import static br.com.flyrpg.regras.dnd5e.Moeda.PO;
import static br.com.flyrpg.regras.dnd5e.Moeda.PP;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.List;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import br.com.flyrpg.regras.dnd5e.srd.Armaduras;
import br.com.flyrpg.regras.dnd5e.srd.Equipamentos;

class InventarioTest {

    /** A mochila do Thorin: cota de malha, mochila, saco de dormir, 10 rações, cantil, corda e 50 PO. */
    private Inventario mochilaDoThorin() {
        return Inventario.VAZIO
                .adicionar(ItemNoInventario.de(Armaduras.COTA_DE_MALHA))       // 55 lb
                .adicionar(ItemNoInventario.de(Equipamentos.MOCHILA, 1))        // 5
                .adicionar(ItemNoInventario.de(Equipamentos.SACO_DE_DORMIR, 1)) // 7
                .adicionar(ItemNoInventario.de(Equipamentos.RACAO, 10))         // 20
                .adicionar(ItemNoInventario.de(Equipamentos.CANTIL, 1))         // 5
                .adicionar(ItemNoInventario.de(Equipamentos.CORDA_DE_CANHAMO, 1)) // 10
                .comBolsa(Bolsa.VAZIA.adicionar(PO, 50));                       // 1
    }

    @Nested
    class Itens {

        @Test
        void mesmoItemViraUmaLinhaSo() {
            Inventario inventario = Inventario.VAZIO
                    .adicionar(ItemNoInventario.de(Equipamentos.TOCHA, 3))
                    .adicionar(ItemNoInventario.de(Equipamentos.TOCHA, 2));

            assertEquals(1, inventario.itens().size());
            assertEquals(5, inventario.item("tocha").orElseThrow().quantidade());
        }

        @Test
        void removerParteDiminuiAQuantidade() {
            Inventario depois = mochilaDoThorin().remover("racao", 3);

            assertEquals(7, depois.item("racao").orElseThrow().quantidade());
        }

        @Test
        void removerTudoTiraALinha() {
            Inventario depois = mochilaDoThorin().remover("cantil", 1);

            assertTrue(depois.item("cantil").isEmpty());
            assertEquals(5, depois.itens().size());
        }

        @Test
        void naoRemoveOQueNaoTem() {
            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> mochilaDoThorin().remover("tocha", 1));

            assertEquals(List.of("Não tem esse item no inventário: tocha"), erro.erros());
        }

        @Test
        void naoRemoveMaisDoQueTem() {
            RegraVioladaException erro = assertThrows(RegraVioladaException.class,
                    () -> mochilaDoThorin().remover("racao", 11));

            assertEquals(List.of("Só tem 10 de Ração (1 dia), não dá pra tirar 11"), erro.erros());
        }

        @Test
        void armaduraEntraComoItem() {
            ItemNoInventario cota = ItemNoInventario.de(Armaduras.COTA_DE_MALHA);

            assertEquals(CategoriaDeItem.ARMADURA, cota.categoria());
            assertEquals(55, cota.pesoTotalEmLibras());
        }

        @Test
        void quantidadeZeroNaoExiste() {
            assertThrows(IllegalArgumentException.class, () -> ItemNoInventario.de(Equipamentos.TOCHA, 0));
        }

        @Test
        void mexerNoInventarioNaoMudaOAntigo() {
            Inventario antes = mochilaDoThorin();

            antes.remover("racao", 5).adicionar(ItemNoInventario.de(Equipamentos.TOCHA, 1));

            assertEquals(10, antes.item("racao").orElseThrow().quantidade());
            assertTrue(antes.item("tocha").isEmpty());
        }
    }

    @Nested
    class ItemProprio {

        @Test
        void pesoDigitadoEmQuilosViraLibras() {
            ItemNoInventario carta = ItemNoInventario.proprio("Carta da Tia", 0.5, UnidadeDePeso.KG, 1);

            assertEquals(1.0, carta.pesoUnitarioEmLibras());
            assertEquals(CategoriaDeItem.PROPRIO, carta.categoria());
        }

        @Test
        void codigoSaiDoNomeSemAcento() {
            assertEquals("proprio-carta-da-tia",
                    ItemNoInventario.proprio("Carta da Tia", 0, UnidadeDePeso.KG, 1).codigo());
            assertEquals("proprio-dente-de-dragao",
                    ItemNoInventario.proprio("  Dente de Dragão! ", 1, UnidadeDePeso.LB, 1).codigo());
        }

        @Test
        void nomeVazioNaoVale() {
            assertThrows(IllegalArgumentException.class,
                    () -> ItemNoInventario.proprio("  ", 1, UnidadeDePeso.KG, 1));
        }
    }

    @Nested
    class Comprar {

        @Test
        void pagaEGuardaOItem() {
            Inventario inventario = Inventario.VAZIO.comBolsa(Bolsa.VAZIA.adicionar(PO, 20));

            Inventario depois = inventario.comprar(SrdDeTeste.regra("armas", "espada-longa", Item.class), 1);

            assertEquals(5, depois.bolsa().po());
            assertEquals(1, depois.item("espada-longa").orElseThrow().quantidade());
        }

        @Test
        void oPrecoMultiplicaPelaQuantidade() {
            Inventario inventario = Inventario.VAZIO.comBolsa(Bolsa.VAZIA.adicionar(PO, 5));

            Inventario depois = inventario.comprar(Equipamentos.RACAO, 10);   // 10 × 5 PP = 5 PO

            assertEquals(Bolsa.VAZIA, depois.bolsa());
            assertEquals(10, depois.item("racao").orElseThrow().quantidade());
        }

        @Test
        void semDinheiroNaoLevaNada() {
            Inventario pobre = Inventario.VAZIO.comBolsa(Bolsa.VAZIA.adicionar(PP, 9));

            assertThrows(RegraVioladaException.class, () -> pobre.comprar(Equipamentos.MOCHILA, 1));
            assertTrue(pobre.itens().isEmpty());
        }
    }

    @Nested
    class PesoECarga {

        @Test
        void somaItensEMoedas() {
            assertEquals(103.0, mochilaDoThorin().pesoEmLibras());   // 102 de itens + 1 das 50 PO
        }

        @Test
        void mostradoEmQuilos() {
            assertEquals("51,5 kg", UnidadeDePeso.KG.formatar(mochilaDoThorin().pesoEmLibras()));
        }

        @Test
        void thorinComFor15CarregaTranquilo() {
            Carga carga = mochilaDoThorin().carga(15, Tamanho.MEDIO, false);

            assertEquals(EstadoDeCarga.LIVRE, carga.estado());
            assertEquals(122, carga.cabeAinda());
        }

        @Test
        void naRegraVarianteEleJaFicaSobrecarregado() {
            Carga carga = mochilaDoThorin().carga(15, Tamanho.MEDIO, true);   // 103 > 75

            assertEquals(EstadoDeCarga.SOBRECARREGADO, carga.estado());
            assertEquals(15, carga.deslocamentoCom(25));
        }
    }
}
