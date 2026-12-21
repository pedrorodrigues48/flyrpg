package br.com.flyrpg.tesouro;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** O mestre distribui tesouros e eles caem no inventário. */
class TesouroApiTest extends ApiTest {

    private String mestre;
    private String pedro;
    private String bia;
    private String url;
    private long thorin;
    private int membroDoPedro;
    private int membroDaBia;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        bia = novoJogador("Bia");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina Perdida\" }");
        long campanha = ((Integer) ler(criada, "$.id")).longValue();
        url = "/api/campanhas/" + campanha + "/tesouros";
        thorin = criarPersonagem(pedro, THORIN);
        String codigo = ler(criada, "$.codigoDeConvite");
        postar("/api/convites/" + codigo, pedro, "{ \"personagemId\": " + thorin + " }").andExpect(status().isOk());
        postar("/api/convites/" + codigo, bia, "{}").andExpect(status().isOk()); // sem personagem
        var mesa = buscar("/api/campanhas/" + campanha, mestre);
        membroDoPedro = ler(mesa, "$.membros[1].id");
        membroDaBia = ler(buscar("/api/campanhas/" + campanha, mestre), "$.membros[2].id");
    }

    @Test
    void moedasEItensCaemNoInventarioEFicamNoRegistro() throws Exception {
        postar(url, mestre, """
                { "descricao": "Baú da cripta",
                  "entregas": [{ "membroId": %d, "po": 50, "pp": 5, "itens": [{ "codigo": "corda-de-canhamo", "quantidade": 1 }] }] }
                """.formatted(membroDoPedro)).andExpect(status().isCreated())
                .andExpect(jsonPath("$[0].personagem").value("Thorin"))
                .andExpect(jsonPath("$[0].entregue").value("5 pp, 50 po, 1× Corda de cânhamo (15 m)"));

        buscar("/api/personagens/" + thorin + "/inventario", pedro)
                .andExpect(jsonPath("$.bolsa.po").value(50))
                .andExpect(jsonPath("$.bolsa.pp").value(5));
        buscar(url, bia).andExpect(jsonPath("$[0].descricao").value("Baú da cripta"));
    }

    @Test
    void jogadorNaoDistribui() throws Exception {
        postar(url, pedro, "{ \"entregas\": [{ \"membroId\": %d, \"po\": 1000 }] }".formatted(membroDoPedro))
                .andExpect(status().isForbidden());
    }

    @Test
    void tudoOuNadaSeUmaEntregaFalha() throws Exception {
        postar(url, mestre, """
                { "entregas": [{ "membroId": %d, "po": 10 }, { "membroId": %d, "po": 10 }] }
                """.formatted(membroDoPedro, membroDaBia)).andExpect(status().isUnprocessableEntity()); // Bia sem personagem

        buscar("/api/personagens/" + thorin + "/inventario", pedro).andExpect(jsonPath("$.bolsa.po").value(0));
        buscar(url, mestre).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void recusaItemInexistenteEntregaVaziaEMembroDeFora() throws Exception {
        postar(url, mestre, "{ \"entregas\": [{ \"membroId\": %d, \"itens\": [{ \"codigo\": \"espada-do-fim\" }] }] }"
                .formatted(membroDoPedro)).andExpect(status().isUnprocessableEntity());
        postar(url, mestre, "{ \"entregas\": [{ \"membroId\": %d }] }".formatted(membroDoPedro))
                .andExpect(status().isUnprocessableEntity());
        postar(url, mestre, "{ \"entregas\": [{ \"membroId\": 9999, \"po\": 1 }] }").andExpect(status().isUnprocessableEntity());
        postar(url, mestre, "{ \"entregas\": [] }").andExpect(status().isBadRequest());
    }
}
