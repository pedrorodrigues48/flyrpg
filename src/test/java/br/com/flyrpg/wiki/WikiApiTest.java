package br.com.flyrpg.wiki;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A wiki da campanha: o que os jogadores veem e o que fica com o mestre. */
class WikiApiTest extends ApiTest {

    private String mestre;
    private String pedro;
    private String url;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina Perdida\" }");
        url = "/api/campanhas/" + ler(criada, "$.id") + "/wiki";
        postar("/api/convites/" + ler(criada, "$.codigoDeConvite"), pedro, "{}").andExpect(status().isOk());
    }

    private long npc(String titulo, boolean revelada) throws Exception {
        return ((Integer) ler(postar(url, mestre, """
                { "tipo": "NPC", "titulo": "%s", "texto": "Anão ferreiro.", "notasDoMestre": "É o vilão.",
                  "revelada": %s }
                """.formatted(titulo, revelada)).andExpect(status().isCreated()), "$.id")).longValue();
    }

    @Test
    void jogadorSoVeOQueFoiReveladoESemOsSegredos() throws Exception {
        npc("Gundren", true);
        npc("Nezznar", false);

        buscar(url, mestre).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].notasDoMestre").value("É o vilão."));
        buscar(url, pedro).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].titulo").value("Gundren"))
                .andExpect(jsonPath("$[0].notasDoMestre").doesNotExist());
    }

    @Test
    void revelarDeixaOJogadorVer() throws Exception {
        long id = npc("Nezznar", false);
        buscar(url, pedro).andExpect(jsonPath("$.length()").value(0));

        trocar(url + "/" + id, mestre, """
                { "tipo": "NPC", "titulo": "Nezznar", "revelada": true }
                """).andExpect(status().isOk()).andExpect(jsonPath("$.revelada").value(true));
        buscar(url, pedro).andExpect(jsonPath("$.length()").value(1));
    }

    @Test
    void aLinhaDoTempoVemNaOrdemEsoOsEventosTemQuando() throws Exception {
        postar(url, mestre, "{ \"tipo\": \"EVENTO\", \"titulo\": \"Segundo\", \"quando\": \"Ano 2\", \"ordem\": 2, \"revelada\": true }");
        postar(url, mestre, "{ \"tipo\": \"EVENTO\", \"titulo\": \"Primeiro\", \"quando\": \"Ano 1\", \"ordem\": 1, \"revelada\": true }");
        postar(url, mestre, "{ \"tipo\": \"LUGAR\", \"titulo\": \"Pedravila\", \"quando\": \"ignorado\", \"ordem\": 9, \"revelada\": true }");

        buscar(url, pedro)
                .andExpect(jsonPath("$[?(@.tipo == 'EVENTO')].titulo").value(org.hamcrest.Matchers.contains("Primeiro", "Segundo")))
                .andExpect(jsonPath("$[?(@.tipo == 'LUGAR')].quando").value(org.hamcrest.Matchers.contains("")))
                .andExpect(jsonPath("$[?(@.tipo == 'LUGAR')].ordem").value(org.hamcrest.Matchers.contains((Object) null)));
    }

    @Test
    void soOMestreEscreve() throws Exception {
        long id = npc("Gundren", true);
        postar(url, pedro, "{ \"tipo\": \"NPC\", \"titulo\": \"Eu\" }").andExpect(status().isForbidden());
        trocar(url + "/" + id, pedro, "{ \"tipo\": \"NPC\", \"titulo\": \"Eu\" }").andExpect(status().isForbidden());
        apagar(url + "/" + id, pedro).andExpect(status().isForbidden());
        apagar(url + "/" + id, mestre).andExpect(status().isNoContent());
        buscar(url, mestre).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void recusaTipoInventadoETituloEmBranco() throws Exception {
        postar(url, mestre, "{ \"tipo\": \"DRAGAO\", \"titulo\": \"X\" }").andExpect(status().is4xxClientError());
        postar(url, mestre, "{ \"tipo\": \"NPC\", \"titulo\": \" \" }").andExpect(status().isBadRequest());
        buscar(url, novoJogador("Caio")).andExpect(status().isForbidden());
    }
}
