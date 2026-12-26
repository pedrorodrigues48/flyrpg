package br.com.flyrpg.loja;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LojaApiTest extends ApiTest {

    private String mestre;
    private String pedro;
    private String lojas;
    private String loja;
    private String bolsa;
    private long thorin;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina\" }");
        lojas = "/api/campanhas/" + ler(criada, "$.id") + "/lojas";
        thorin = criarPersonagem(pedro, THORIN);
        postar("/api/convites/" + ler(criada, "$.codigoDeConvite"), pedro, "{ \"personagemId\": " + thorin + " }").andExpect(status().isOk());
        bolsa = "/api/personagens/" + thorin + "/inventario/moedas";
        loja = lojas + "/" + ler(postar(lojas, mestre, "{ \"nome\": \"Ferraria do Osk\", \"compraPor\": 50 }")
                .andExpect(status().isCreated()), "$.lojas[0].id");
    }

    private void abrir() throws Exception {
        trocar(loja, mestre, "{ \"nome\": \"Ferraria do Osk\", \"compraPor\": 50, \"aberta\": true }").andExpect(status().isOk());
    }

    @Test
    void lojaFechadaNaoExisteParaOJogador() throws Exception {
        trocar(loja + "/itens", mestre, "{ \"codigo\": \"tocha\" }").andExpect(status().isOk());
        buscar(lojas, pedro).andExpect(jsonPath("$.lojas.length()").value(0));
        postar(loja + "/compras", pedro, "{ \"codigo\": \"tocha\", \"quantidade\": 1 }").andExpect(status().isNotFound());
        postar(loja + "/vendas", pedro, "{ \"codigo\": \"tocha\", \"quantidade\": 1 }").andExpect(status().isNotFound());
        abrir();
        buscar(lojas, pedro).andExpect(jsonPath("$.lojas[0].itens[0].nome").value("Tocha"))
                .andExpect(jsonPath("$.personagem").value("Thorin"));
    }

    @Test
    void comprarPagaComABolsaBaixaOEstoqueEVaiParaORegistro() throws Exception {
        abrir();
        trocar(loja + "/itens", mestre, "{ \"codigo\": \"espada-longa\", \"preco\": { \"quantidade\": 20, \"moeda\": \"PO\" }, \"estoque\": 2 }").andExpect(status().isOk());
        trocar(bolsa, pedro, "{ \"po\": 50 }").andExpect(status().isOk());
        postar(loja + "/compras", pedro, "{ \"codigo\": \"espada-longa\", \"quantidade\": 3 }")
                .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.erros[0]").value("A loja só tem 2 de Espada longa"));
        postar(loja + "/compras", pedro, "{ \"codigo\": \"espada-longa\", \"quantidade\": 2 }").andExpect(status().isOk())
                .andExpect(jsonPath("$.bolsa.po").value(10)).andExpect(jsonPath("$.lojas[0].itens[0].estoque").value(0));
        postar(loja + "/compras", pedro, "{ \"codigo\": \"espada-longa\", \"quantidade\": 1 }")
                .andExpect(jsonPath("$.erros[0]").value("Espada longa acabou"));
        buscar(lojas.replace("/lojas", "/tesouros"), mestre).andExpect(jsonPath("$[0].descricao").value("Comprou em Ferraria do Osk"))
                .andExpect(jsonPath("$[0].entregue").value("2× Espada longa por 40 po"));
    }

    @Test
    void semMoedaNadaMuda() throws Exception {
        abrir();
        trocar(loja + "/itens", mestre, "{ \"codigo\": \"espada-longa\", \"estoque\": 1 }").andExpect(status().isOk());
        postar(loja + "/compras", pedro, "{ \"codigo\": \"espada-longa\", \"quantidade\": 1 }").andExpect(status().isUnprocessableContent());
        buscar(lojas, pedro).andExpect(jsonPath("$.lojas[0].itens[0].estoque").value(1)).andExpect(jsonPath("$.lojas[0].vende.length()").value(0));
    }

    @Test
    void venderPagaAParteCombinada() throws Exception {
        abrir();
        postar("/api/personagens/" + thorin + "/inventario/itens", pedro, "{ \"codigo\": \"espada-longa\" }").andExpect(status().isOk());
        buscar(lojas, pedro).andExpect(jsonPath("$.lojas[0].vende[0].paga").value("5 pp, 7 po"));
        postar(loja + "/vendas", pedro, "{ \"codigo\": \"espada-longa\", \"quantidade\": 2 }").andExpect(status().isUnprocessableContent());
        postar(loja + "/vendas", pedro, "{ \"codigo\": \"espada-longa\", \"quantidade\": 1 }").andExpect(status().isOk())
                .andExpect(jsonPath("$.bolsa.po").value(7)).andExpect(jsonPath("$.bolsa.pp").value(5))
                .andExpect(jsonPath("$.lojas[0].vende.length()").value(0));
    }

    @Test
    void itemMagicoPrecisaDePrecoEGrupoEntraDeUmaVez() throws Exception {
        trocar(loja + "/itens", mestre, "{ \"codigo\": \"adaga-venenosa\" }").andExpect(status().isUnprocessableContent());
        trocar(loja + "/itens", mestre, "{ \"codigo\": \"adaga-venenosa\", \"preco\": { \"quantidade\": 2000001, \"moeda\": \"PO\" } }").andExpect(status().isUnprocessableContent());
        trocar(loja + "/itens", mestre, "{ \"codigo\": \"adaga\", \"preco\": { \"quantidade\": 9, \"moeda\": \"PO\" } }").andExpect(status().isOk());
        postar(loja + "/itens/grupo", mestre, "{ \"grupo\": \"ARMA\" }").andExpect(status().isOk())
                .andExpect(jsonPath("$.lojas[0].itens.length()").value(37))
                .andExpect(jsonPath("$.lojas[0].itens[?(@.codigo == 'adaga')].preco.quantidade").value(9));
        // Dos mágicos, só a poção de cura tem preço no SRD
        postar(loja + "/itens/grupo", mestre, "{ \"grupo\": \"MAGICO\" }").andExpect(status().isOk())
                .andExpect(jsonPath("$.lojas[0].itens.length()").value(38));
    }

    @Test
    void soOMestreMontaALoja() throws Exception {
        abrir();
        postar(lojas, pedro, "{ \"nome\": \"Minha\" }").andExpect(status().isForbidden());
        trocar(loja, pedro, "{ \"nome\": \"Minha\" }").andExpect(status().isForbidden());
        trocar(loja + "/itens", pedro, "{ \"codigo\": \"tocha\" }").andExpect(status().isForbidden());
        postar(loja + "/itens/grupo", pedro, "{ \"grupo\": \"ARMA\" }").andExpect(status().isForbidden());
        apagar(loja, pedro).andExpect(status().isForbidden());
        buscar(lojas, novoJogador("Caio")).andExpect(status().isForbidden());
        // Loja de outra campanha não é achada por esta
        String outra = "/api/campanhas/" + ler(postar("/api/campanhas", mestre, "{ \"nome\": \"Outra\" }"), "$.id") + "/lojas/";
        apagar(outra + loja.substring(loja.lastIndexOf('/') + 1), mestre).andExpect(status().isNotFound());
        apagar(loja, mestre).andExpect(status().isOk()).andExpect(jsonPath("$.lojas.length()").value(0));
    }
}
