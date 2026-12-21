package br.com.flyrpg.inventario;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class InventarioApiTest extends ApiTest {

    String pedro;
    long thorin;
    String inventario;

    @BeforeEach
    void criarThorin() throws Exception {
        pedro = novoJogador("Pedro");
        thorin = criarPersonagem(pedro, THORIN);
        inventario = "/api/personagens/" + thorin + "/inventario";
    }

    void ganhar(String codigo, int quantidade) throws Exception {
        postar(inventario + "/itens", pedro, """
                { "codigo": "%s", "quantidade": %d }
                """.formatted(codigo, quantidade))
                .andExpect(status().isOk());
    }

    void moedas(String json) throws Exception {
        trocar(inventario + "/moedas", pedro, json).andExpect(status().isOk());
    }

    @Nested
    class Itens {

        @Test
        void oInventarioComecaVazioComACapacidadeDaForca() throws Exception {
            // FOR 15 × 15 lb = 225 lb = 112,5 kg
            buscar(inventario, pedro)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.itens.length()").value(0))
                    .andExpect(jsonPath("$.unidade").value("KG"))
                    .andExpect(jsonPath("$.peso.valor").value(0.0))
                    .andExpect(jsonPath("$.carga.estado").value("LIVRE"))
                    .andExpect(jsonPath("$.carga.capacidade").value(112.5));
        }

        @Test
        void ganharUmItemDoSrdSomaOPesoEmQuilos() throws Exception {
            ganhar("cota-de-malha", 1);

            buscar(inventario, pedro)
                    .andExpect(jsonPath("$.itens[0].nome").value("Cota de Malha"))
                    .andExpect(jsonPath("$.itens[0].categoria").value("ARMADURA"))
                    .andExpect(jsonPath("$.peso.valor").value(27.5))
                    .andExpect(jsonPath("$.peso.texto").value("27,5 kg"));
        }

        @Test
        void oMesmoInventarioPodeVirEmLibras() throws Exception {
            ganhar("cota-de-malha", 1);

            buscar(inventario + "?unidade=LB", pedro)
                    .andExpect(jsonPath("$.peso.valor").value(55.0))
                    .andExpect(jsonPath("$.peso.texto").value("55 lb"))
                    .andExpect(jsonPath("$.carga.capacidade").value(225.0));
        }

        @Test
        void ganharDeNovoOMesmoItemSomaAQuantidade() throws Exception {
            ganhar("tocha", 2);
            ganhar("tocha", 3);

            buscar(inventario, pedro)
                    .andExpect(jsonPath("$.itens.length()").value(1))
                    .andExpect(jsonPath("$.itens[0].quantidade").value(5));
        }

        @Test
        void itemQueNaoExisteNoCatalogoDevolve422() throws Exception {
            postar(inventario + "/itens", pedro, """
                    { "codigo": "sabre-de-luz" }
                    """)
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.erros[0]").value("Item não existe no catálogo: sabre-de-luz"));
        }

        @Test
        void umItemProprioEntraComOPesoNaUnidadeEscolhida() throws Exception {
            postar(inventario + "/itens-proprios", pedro, """
                    { "nome": "Mapa do tesouro", "peso": 1, "unidade": "KG" }
                    """)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.itens[0].codigo").value("proprio-mapa-do-tesouro"))
                    .andExpect(jsonPath("$.itens[0].categoria").value("PROPRIO"))
                    .andExpect(jsonPath("$.itens[0].pesoUnitario").value(1.0));
        }

        @Test
        void removerTiraAQuantidadePedidaEApagaQuandoZera() throws Exception {
            ganhar("tocha", 3);

            apagar(inventario + "/itens/tocha?quantidade=2", pedro)
                    .andExpect(jsonPath("$.itens[0].quantidade").value(1));
            apagar(inventario + "/itens/tocha", pedro)
                    .andExpect(jsonPath("$.itens.length()").value(0));
        }

        @Test
        void naoDaPraTirarMaisDoQueTem() throws Exception {
            ganhar("tocha", 1);

            apagar(inventario + "/itens/tocha?quantidade=2", pedro)
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.erros[0]").value("Só tem 1 de Tocha, não dá pra tirar 2"));
        }

        @Test
        void pesoAcimaDaCapacidadeMudaOEstadoDaCarga() throws Exception {
            ganhar("placas", 4); // 4 × 65 lb = 260 lb, acima dos 225 lb

            buscar(inventario, pedro).andExpect(jsonPath("$.carga.estado").value("ACIMA_DA_CAPACIDADE"));
        }
    }

    @Nested
    class Moedas {

        @Test
        void comprarPagaPeloPrecoDoCatalogo() throws Exception {
            moedas("""
                    { "pc": 0, "pp": 0, "pe": 0, "po": 10, "pl": 0 }
                    """);

            postar(inventario + "/compras", pedro, """
                    { "codigo": "corda-de-canhamo", "quantidade": 2 }
                    """)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.bolsa.po").value(8))
                    .andExpect(jsonPath("$.itens[0].quantidade").value(2));
        }

        @Test
        void semDinheiroACompraEhRecusada() throws Exception {
            postar(inventario + "/compras", pedro, """
                    { "codigo": "espada-longa" }
                    """)
                    .andExpect(status().isUnprocessableContent());

            buscar(inventario, pedro).andExpect(jsonPath("$.itens.length()").value(0));
        }

        @Test
        void pagarComMoedaGrandeDaTroco() throws Exception {
            moedas("""
                    { "pc": 0, "pp": 0, "pe": 0, "po": 1, "pl": 0 }
                    """);

            postar(inventario + "/pagamentos", pedro, """
                    { "quantidade": 5, "moeda": "PP" }
                    """)
                    .andExpect(jsonPath("$.bolsa.po").value(0))
                    .andExpect(jsonPath("$.bolsa.pp").value(5));
        }

        @Test
        void asMoedasTambemPesam() throws Exception {
            moedas("""
                    { "pc": 0, "pp": 0, "pe": 0, "po": 50, "pl": 0 }
                    """);

            buscar(inventario + "?unidade=LB", pedro).andExpect(jsonPath("$.peso.valor").value(1.0));
        }

        @Test
        void moedaNegativaDevolve400() throws Exception {
            trocar(inventario + "/moedas", pedro, """
                    { "pc": -1, "pp": 0, "pe": 0, "po": 0, "pl": 0 }
                    """)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.title").value("JSON inválido"))
                    .andExpect(jsonPath("$.motivo", containsString("não pode ser negativa")));
        }
    }

    @Nested
    class ArmaduraVestida {

        String ficha() {
            return "/api/personagens/" + thorin + "/ficha";
        }

        @Test
        void vestirACotaDeMalhaMudaACaDaFicha() throws Exception {
            ganhar("cota-de-malha", 1);
            ganhar("escudo", 1);

            trocar(inventario + "/equipamento", pedro, """
                    { "armadura": "cota-de-malha", "escudo": true }
                    """)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.armaduraVestida").value("cota-de-malha"))
                    .andExpect(jsonPath("$.itens[0].vestido").value(true));

            buscar(ficha(), pedro)
                    .andExpect(jsonPath("$.ficha.classeDeArmadura").value(18))
                    .andExpect(jsonPath("$.ficha.desvantagemEmFurtividade").value(true));
        }

        @Test
        void soVesteOQueEstaNoInventario() throws Exception {
            trocar(inventario + "/equipamento", pedro, """
                    { "armadura": "cota-de-malha", "escudo": false }
                    """)
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.erros[0]").value("Cota de Malha não está no inventário"));
        }

        @Test
        void largarAArmaduraVestidaTiraElaDoCorpo() throws Exception {
            ganhar("cota-de-malha", 1);
            trocar(inventario + "/equipamento", pedro, """
                    { "armadura": "cota-de-malha", "escudo": false }
                    """);

            apagar(inventario + "/itens/cota-de-malha", pedro)
                    .andExpect(jsonPath("$.armaduraVestida").doesNotExist());

            buscar(ficha(), pedro).andExpect(jsonPath("$.ficha.classeDeArmadura").value(10));
        }
    }

    @Test
    void oInventarioDosOutrosEhProibido() throws Exception {
        buscar(inventario, novoJogador("Ana")).andExpect(status().isForbidden());
    }
}
