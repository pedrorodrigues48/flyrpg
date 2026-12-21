package br.com.flyrpg.campanha;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.Test;

class CampanhaApiTest extends ApiTest {

    private static final String MINA = """
            { "nome": "A Mina Perdida", "descricao": "Sextas à noite" }
            """;

    private long criarCampanha(String token) throws Exception {
        Integer id = ler(postar("/api/campanhas", token, MINA).andExpect(status().isCreated()), "$.id");
        return id.longValue();
    }

    @Test
    void quemCriaACampanhaEhOMestreDela() throws Exception {
        String ana = novoJogador("Ana");

        postar("/api/campanhas", ana, MINA)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.meuPapel").value("MESTRE"))
                .andExpect(jsonPath("$.sistema").value("DND_5E"))
                .andExpect(jsonPath("$.membros.length()").value(1))
                .andExpect(jsonPath("$.membros[0].nome").value("Ana"))
                .andExpect(jsonPath("$.membros[0].souEu").value(true));

        buscar("/api/campanhas", ana)
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].mestre").value("Ana"))
                .andExpect(jsonPath("$[0].jogadores").value(0));
    }

    @Test
    void campanhaSemNomeNaoPassa() throws Exception {
        String ana = novoJogador("Ana");

        postar("/api/campanhas", ana, "{ \"nome\": \"   \" }").andExpect(status().isBadRequest());
    }

    @Test
    void quemNaoParticipaNaoVeNemMexe() throws Exception {
        long campanha = criarCampanha(novoJogador("Ana"));
        String intruso = novoJogador("Bruno");

        buscar("/api/campanhas/" + campanha, intruso).andExpect(status().isForbidden());
        trocar("/api/campanhas/" + campanha, intruso, MINA).andExpect(status().isForbidden());
        apagar("/api/campanhas/" + campanha, intruso).andExpect(status().isForbidden());
        buscar("/api/campanhas", intruso).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void oMestreEditaEApaga() throws Exception {
        String ana = novoJogador("Ana");
        long campanha = criarCampanha(ana);

        trocar("/api/campanhas/" + campanha, ana, "{ \"nome\": \"Ilhas de Sal\" }")
                .andExpect(jsonPath("$.nome").value("Ilhas de Sal"))
                .andExpect(jsonPath("$.descricao").value(""));

        apagar("/api/campanhas/" + campanha, ana).andExpect(status().isNoContent());
        buscar("/api/campanhas/" + campanha, ana).andExpect(status().isNotFound());
    }
}
