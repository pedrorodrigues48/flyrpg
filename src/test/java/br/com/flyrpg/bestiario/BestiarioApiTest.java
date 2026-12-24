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

    @Test
    void oBestiarioTemOsMonstrosTodosDoSrdComAsAcoes() throws Exception {
        api.perform(get("/api/compendio/monstros"))
                .andExpect(jsonPath("$.length()").value(334))
                .andExpect(jsonPath("$[?(@.codigo == 'lobo')].habilidades[?(@.nome == 'Mordida')].danos[0].dados").value("2d4+2"))
                .andExpect(jsonPath("$[?(@.codigo == 'dragao-vermelho-anciao')].voo").value(80));
    }

    /** Duplicar no bestiário: tudo que o original tem volta igual na cópia. */
    @Test
    void osCamposNovosVaoEVoltam() throws Exception {
        String completo = GOBLIN_CHEFE.replace("\"nd\": \"1\"", """
                "nd": "1", "armadura": "couro, escudo", "voo": 60, "paira": true, "natacao": 20,
                "salvaguardas": { "DESTREZA": 4 }, "pericias": { "FURTIVIDADE": 6 },
                "defesas": [{ "tipo": "RESISTENTE", "danos": ["CORTANTE"], "quando": "SO_NAO_MAGICO" }],
                "condicoesImunes": ["ENFEITICADO"], "imuneAExaustao": true, "sentidos": "Visão no escuro 18 m",
                "percepcaoPassiva": 9, "idiomas": "Goblin", "descricao": "Manda nos outros.",
                "habilidades": [{ "nome": "Sopro", "onde": "ACAO", "uso": "Recarga 5–6", "descricao": "Fumaça.",
                  "salvaguarda": { "atributo": "CONSTITUICAO", "cd": 11, "aoPassar": "METADE" },
                  "danos": [{ "dados": "2d6", "tipo": "VENENO", "quando": "SALVAGUARDA" }] }]""");
        postar(url, mestre, completo).andExpect(status().isCreated());

        buscar(url, mestre).andExpect(jsonPath("$[0].voo").value(60)).andExpect(jsonPath("$[0].paira").value(true))
                .andExpect(jsonPath("$[0].salvaguardas.DESTREZA").value(4))
                .andExpect(jsonPath("$[0].pericias.FURTIVIDADE").value(6))
                .andExpect(jsonPath("$[0].defesas[0].quando").value("SO_NAO_MAGICO"))
                .andExpect(jsonPath("$[0].condicoesImunes[0]").value("ENFEITICADO"))
                .andExpect(jsonPath("$[0].habilidades[0].uso").value("Recarga 5–6"))
                .andExpect(jsonPath("$[0].habilidades[0].salvaguarda.cd").value(11))
                .andExpect(jsonPath("$[0].habilidades[0].danos[0].dados").value("2d6"));
        postar(url, mestre, completo.replace("2d6", "muitos")).andExpect(status().is4xxClientError());
        postar(url, mestre, completo.replace("\"voo\": 60", "\"voo\": 900")).andExpect(status().isUnprocessableEntity());
    }

    /** Criado no compêndio, fora de qualquer campanha: o mestre usa na mesa dele, e os jogadores nem sabem. */
    @Test
    void oMonstroQueOMestreCriouNoCompendioServeNaMesaDele() throws Exception {
        String novo = """
                { "nome": "Sapo de Brasa", "dados": { "tamanho": "Médio", "tipo": "Fera", "classeDeArmadura": 12,
                  "pv": 9, "deslocamento": 20, "nd": "1/4", "atributos": { "forca": 10, "destreza": 10,
                  "constituicao": 10, "inteligencia": 2, "sabedoria": 10, "carisma": 5 } } }""";
        var criado = postar("/api/conteudos?tipo=MONSTRO", mestre, novo).andExpect(status().isCreated());
        String encontro = "[{ \"monstroId\": " + ler(criado, "$.id") + ", \"quantidade\": 1 }]";
        String encontros = url.replace("/monstros", "/encontros/avaliar");

        buscar(url, mestre).andExpect(jsonPath("$.length()").value(1)).andExpect(jsonPath("$[0].nome").value("Sapo de Brasa"));
        postar(encontros, mestre, encontro).andExpect(jsonPath("$.xpTotal").value(50));
        buscar("/api/conteudos/" + ler(criado, "$.id"), pedro).andExpect(status().isNotFound());

        // Um monstro do jogador não aparece para o mestre
        var doPedro = postar("/api/conteudos?tipo=MONSTRO", pedro, novo).andExpect(status().isCreated());
        buscar(url, mestre).andExpect(jsonPath("$.length()").value(1));
        postar(encontros, mestre, "[{ \"monstroId\": " + ler(doPedro, "$.id") + ", \"quantidade\": 1 }]")
                .andExpect(status().isNotFound());
    }

    /** O código de um monstro próprio não abre porta para quem não pode ver. */
    @Test
    void oCodigoDeUmMonstroProprioNaoServeComoSrd() throws Exception {
        postar(url, mestre, GOBLIN_CHEFE).andExpect(status().isCreated());
        String outroMestre = novoJogador("Caio");
        String dela = "/api/campanhas/" + ler(postar("/api/campanhas", outroMestre, "{ \"nome\": \"Outra\" }"), "$.id");

        postar(dela + "/encontros", outroMestre,
                "{ \"nome\": \"Espiar\", \"criaturas\": [{ \"codigo\": \"proprio-goblin-chefe\", \"quantidade\": 1 }] }")
                .andExpect(status().isNotFound());
    }
}
