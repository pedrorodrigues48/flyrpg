package br.com.flyrpg.encontro;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Montar encontros e medir a dificuldade pelo grupo da mesa. */
class EncontroApiTest extends ApiTest {

    private String mestre;
    private String pedro;
    private String codigoDeConvite;
    private String url;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina Perdida\" }");
        url = "/api/campanhas/" + ler(criada, "$.id") + "/encontros";
        codigoDeConvite = ler(criada, "$.codigoDeConvite");
    }

    private void entrarComThorin() throws Exception {
        long thorin = criarPersonagem(pedro, THORIN);
        postar("/api/convites/" + codigoDeConvite, pedro, "{ \"personagemId\": " + thorin + " }")
                .andExpect(status().isOk());
    }

    @Test
    void medeADificuldadePeloGrupo() throws Exception {
        entrarComThorin(); // um personagem de nível 1: baixa 50, moderada 75, alta 100
        String quatroGoblins = "[{ \"codigo\": \"goblin\", \"quantidade\": 4 }]"; // 4 x 50 = 200 XP

        postar(url + "/avaliar", mestre, quatroGoblins)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.xpTotal").value(200))
                .andExpect(jsonPath("$.avaliacao.dificuldade").value("ALTA"))
                .andExpect(jsonPath("$.avaliacao.orcamento.alta").value(100));

        postar(url + "/avaliar", mestre, "[{ \"codigo\": \"rato-gigante\", \"quantidade\": 1 }]") // 25 XP
                .andExpect(jsonPath("$.avaliacao.dificuldade").value("FACIL"));
        postar(url + "/avaliar", mestre, "[{ \"codigo\": \"goblin\", \"quantidade\": 1 }]") // 50 XP
                .andExpect(jsonPath("$.avaliacao.dificuldade").value("BAIXA"));
    }

    @Test
    void semPersonagensNaMesaNaoHaAvaliacao() throws Exception {
        postar(url + "/avaliar", mestre, "[{ \"codigo\": \"goblin\", \"quantidade\": 2 }]")
                .andExpect(jsonPath("$.xpTotal").value(100))
                .andExpect(jsonPath("$.avaliacao").doesNotExist());
    }

    @Test
    void salvaListaEditaEApaga() throws Exception {
        entrarComThorin();
        long id = ((Integer) ler(postar(url, mestre, """
                { "nome": "Emboscada", "criaturas": [{ "codigo": "lobo", "quantidade": 2 }] }
                """).andExpect(status().isCreated()), "$.id")).longValue();

        buscar(url, mestre).andExpect(jsonPath("$[0].nome").value("Emboscada"))
                .andExpect(jsonPath("$[0].criaturas[0].nome").value("Lobo"))
                .andExpect(jsonPath("$[0].xpTotal").value(100));

        trocar(url + "/" + id, mestre, """
                { "nome": "Emboscada (revista)", "criaturas": [{ "codigo": "goblin", "quantidade": 1 }] }
                """).andExpect(jsonPath("$.nome").value("Emboscada (revista)"))
                .andExpect(jsonPath("$.xpTotal").value(50));

        apagar(url + "/" + id, mestre).andExpect(status().isNoContent());
        buscar(url, mestre).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void aceitaMonstroProprioEntraSoOdaCampanha() throws Exception {
        String monstroUrl = url.replace("/encontros", "/monstros");
        long id = ((Integer) ler(postar(monstroUrl, mestre, """
                { "nome": "Goblin Chefe", "tamanho": "Pequeno", "tipo": "Humanoide", "classeDeArmadura": 17,
                  "pv": 21, "deslocamento": 30, "forca": 10, "destreza": 14, "constituicao": 10,
                  "inteligencia": 10, "sabedoria": 8, "carisma": 10, "nd": "1" }
                """), "$.id")).longValue();

        postar(url + "/avaliar", mestre, "[{ \"monstroId\": " + id + ", \"quantidade\": 2 }]")
                .andExpect(jsonPath("$.xpTotal").value(400));

        String outro = novoJogador("Caio");
        var outra = postar("/api/campanhas", outro, "{ \"nome\": \"Outra\" }");
        postar("/api/campanhas/" + ler(outra, "$.id") + "/encontros/avaliar", outro,
                "[{ \"monstroId\": " + id + ", \"quantidade\": 1 }]").andExpect(status().isNotFound());
    }

    @Test
    void recusaMonstroInexistenteJogadorEQuantidadeAbsurda() throws Exception {
        postar(url + "/avaliar", mestre, "[{ \"codigo\": \"dragao-rosa\", \"quantidade\": 1 }]")
                .andExpect(status().isNotFound());
        postar(url + "/avaliar", mestre, "[{ \"codigo\": \"goblin\", \"quantidade\": 0 }]")
                .andExpect(status().isBadRequest());
        postar(url + "/avaliar", mestre, "[{ \"quantidade\": 1 }]").andExpect(status().isUnprocessableEntity());
        postar(url + "/avaliar", pedro, "[{ \"codigo\": \"goblin\", \"quantidade\": 1 }]")
                .andExpect(status().isForbidden());
    }
}
