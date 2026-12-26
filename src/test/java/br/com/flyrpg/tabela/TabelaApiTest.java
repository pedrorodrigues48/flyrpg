package br.com.flyrpg.tabela;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.Test;

class TabelaApiTest extends ApiTest {

    @Test
    void criaSorteiaEditaEApaga() throws Exception {
        String ana = novoJogador("Ana");
        String minha = "/api/tabelas/" + ler(postar("/api/tabelas", ana, "{ \"nome\": \"Clima\", \"texto\": \"1-5: Sol\\n6: Chuva\" }")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.faces").value(6)), "$.id");
        dados.proximos(6);
        postar(minha + "/sorteio", ana, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.dado").value(6)).andExpect(jsonPath("$.texto").value("Chuva"));
        trocar(minha, ana, "{ \"nome\": \"Clima\", \"texto\": \"Neve\" }").andExpect(status().isOk()).andExpect(jsonPath("$.faces").value(1));
        trocar(minha, ana, "{ \"nome\": \"Clima\", \"texto\": \"2: Neve\" }").andExpect(status().isUnprocessableContent());
        apagar(minha, ana).andExpect(status().isNoContent());
        buscar("/api/tabelas", ana).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void aTabelaDeOutraPessoaNaoExiste() throws Exception {
        String ana = novoJogador("Ana");
        String bia = novoJogador("Bia");
        String daAna = "/api/tabelas/" + ler(postar("/api/tabelas", ana, "{ \"nome\": \"Clima\", \"texto\": \"Sol\" }"), "$.id");
        buscar("/api/tabelas", bia).andExpect(jsonPath("$.length()").value(0));
        postar(daAna + "/sorteio", bia, null).andExpect(status().isNotFound());
        trocar(daAna, bia, "{ \"nome\": \"X\", \"texto\": \"Y\" }").andExpect(status().isNotFound());
        apagar(daAna, bia).andExpect(status().isNotFound());
        buscar("/api/tabelas", null).andExpect(status().isUnauthorized());
    }
}
