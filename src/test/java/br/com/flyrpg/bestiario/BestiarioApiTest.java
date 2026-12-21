package br.com.flyrpg.bestiario;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Monstros do SRD (públicos) e os da campanha (só do mestre). */
class BestiarioApiTest extends ApiTest {

    private static final String GOBLIN_CHEFE = """
            { "nome": "Goblin Chefe", "tamanho": "Pequeno", "tipo": "Humanoide (goblinoide)",
              "alinhamento": "Neutro e mau", "classeDeArmadura": 17, "pv": 21, "dadosDeVida": "6d6",
              "deslocamento": 30, "forca": 10, "destreza": 14, "constituicao": 10, "inteligencia": 10,
              "sabedoria": 8, "carisma": 10, "nd": "1", "acoes": "Cimitarra. +4, 1d6+2 cortante." }
            """;

    private String mestre;
    private String pedro;
    private String url;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina Perdida\" }");
        url = "/api/campanhas/" + ler(criada, "$.id") + "/monstros";
        postar("/api/convites/" + ler(criada, "$.codigoDeConvite"), pedro, "{}").andExpect(status().isOk());
    }

    @Test
    void osMonstrosDoSrdSaoPublicos() throws Exception {
        api.perform(get("/api/compendio/monstros"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.codigo == 'goblin')].nome").value("Goblin"))
                .andExpect(jsonPath("$[?(@.codigo == 'goblin')].xp").value(50))
                .andExpect(jsonPath("$[?(@.codigo == 'goblin')].proprio").value(false));
    }

    @Test
    void oMestreCriaListaEdita() throws Exception {
        long id = ((Integer) ler(postar(url, mestre, GOBLIN_CHEFE).andExpect(status().isCreated())
                .andExpect(jsonPath("$.xp").value(200)).andExpect(jsonPath("$.proprio").value(true)), "$.id"))
                .longValue();

        buscar(url, mestre).andExpect(jsonPath("$[0].nome").value("Goblin Chefe"))
                .andExpect(jsonPath("$[0].atributos.destreza").value(14));

        trocar(url + "/" + id, mestre, GOBLIN_CHEFE.replace("\"pv\": 21", "\"pv\": 30"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.pv").value(30));
        apagar(url + "/" + id, mestre).andExpect(status().isNoContent());
        buscar(url, mestre).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void jogadorNaoVeNemCria() throws Exception {
        buscar(url, pedro).andExpect(status().isForbidden());
        postar(url, pedro, GOBLIN_CHEFE).andExpect(status().isForbidden());
    }

    @Test
    void recusaNdInventadoEAtributoForaDoLimite() throws Exception {
        postar(url, mestre, GOBLIN_CHEFE.replace("\"nd\": \"1\"", "\"nd\": \"1/3\"")).andExpect(status().isUnprocessableEntity());
        postar(url, mestre, GOBLIN_CHEFE.replace("\"forca\": 10", "\"forca\": 31")).andExpect(status().isBadRequest());
        postar(url, mestre, GOBLIN_CHEFE.replace("Goblin Chefe", " ")).andExpect(status().isBadRequest());
    }

    @Test
    void umMonstroDeOutraCampanhaNaoSeEdita() throws Exception {
        long id = ((Integer) ler(postar(url, mestre, GOBLIN_CHEFE), "$.id")).longValue();
        String outroMestre = novoJogador("Caio");
        var outra = postar("/api/campanhas", outroMestre, "{ \"nome\": \"Outra\" }");
        String urlDela = "/api/campanhas/" + ler(outra, "$.id") + "/monstros";

        trocar(urlDela + "/" + id, outroMestre, GOBLIN_CHEFE).andExpect(status().isNotFound());
        apagar(urlDela + "/" + id, outroMestre).andExpect(status().isNotFound());
    }
}
