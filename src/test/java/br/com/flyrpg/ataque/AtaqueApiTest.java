package br.com.flyrpg.ataque;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Thorin tem FOR 15 (+2) e proficiência +2. */
class AtaqueApiTest extends ApiTest {

    private static final String SABRE = """
            { "nome": "Sabre de Vidro", "fonte": "Caderno da mesa",
              "efeitos": [{ "tipo": "ATAQUE", "valor": 1 }, { "tipo": "DANO", "valor": 2 }],
              "dados": { "pesoEmLibras": 2, "arma": { "categoria": "MARCIAL", "aDistancia": false, "dano": "1d6",
                         "tipoDeDano": "CORTANTE", "propriedades": ["ACUIDADE", "LEVE"] } } }
            """;

    private String pedro;
    private String personagem;

    @BeforeEach
    void thorin() throws Exception {
        pedro = novoJogador("Pedro");
        personagem = "/api/personagens/" + criarPersonagem(pedro, THORIN);
    }

    private void ganhar(String codigo) throws Exception {
        postar(personagem + "/inventario/itens", pedro, "{ \"codigo\": \"" + codigo + "\" }").andExpect(status().isOk());
    }

    private org.springframework.test.web.servlet.ResultActions rolar(String codigo, String pedido) throws Exception {
        return postar(personagem + "/ataques/" + codigo + "/rolagens", pedro, pedido);
    }

    @Test
    void aFichaMostraAsArmasDoInventarioEOGolpeDesarmado() throws Exception {
        ganhar("espada-longa");
        ganhar("tocha");

        buscar(personagem + "/ataques", pedro).andExpect(status().isOk())
                .andExpect(jsonPath("$.porAcao").value(1))
                .andExpect(jsonPath("$.ataques[*].codigo", contains("espada-longa", "desarmado")))
                .andExpect(jsonPath("$.ataques[0].formas[0].bonus").value(4))
                .andExpect(jsonPath("$.ataques[0].formas[0].dano").value("1d8+2"))
                .andExpect(jsonPath("$.ataques[0].formas[1].dano").value("1d10+2"))
                .andExpect(jsonPath("$.ataques[0].propriedades", contains("Versátil")));
    }

    @Test
    void umCliqueRolaOAtaqueEODano() throws Exception {
        ganhar("espada-longa");
        dados.proximos(12, 5);

        rolar("espada-longa", "{}").andExpect(status().isCreated())
                .andExpect(jsonPath("$.ataque.total").value(16))
                .andExpect(jsonPath("$.dano.expressao").value("1d8+2"))
                .andExpect(jsonPath("$.danoTotal").value(7))
                .andExpect(jsonPath("$.tipoDeDano").value("CORTANTE"))
                .andExpect(jsonPath("$.critico").value(false));
        // As duas rolagens ficam no histórico
        buscar("/api/rolagens", pedro)
                .andExpect(jsonPath("$[*].descricao", contains("Dano: Espada longa", "Ataque: Espada longa")));
    }

    @Test
    void vinteNaturalDobraOsDadosEUmNaturalNaoTemDano() throws Exception {
        ganhar("espada-longa");
        dados.proximos(20, 8, 7, 1);

        rolar("espada-longa", "{}").andExpect(jsonPath("$.critico").value(true))
                .andExpect(jsonPath("$.dano.expressao").value("2d8+2"))
                .andExpect(jsonPath("$.danoTotal").value(17));
        rolar("espada-longa", "{}").andExpect(jsonPath("$.ataque.umNatural").value(true))
                .andExpect(jsonPath("$.dano", nullValue()))
                .andExpect(jsonPath("$.danoTotal", nullValue()));
    }

    @Test
    void aCondicaoViraDesvantagemEUmaVantagemAnula() throws Exception {
        ganhar("espada-longa");
        postar(personagem + "/estado/condicoes", pedro, "{ \"condicao\": \"ENVENENADO\" }").andExpect(status().isOk());

        buscar(personagem + "/ataques", pedro).andExpect(jsonPath("$.modo").value("DESVANTAGEM"));
        rolar("espada-longa", "{}").andExpect(jsonPath("$.ataque.modo").value("DESVANTAGEM"));
        rolar("espada-longa", "{ \"modo\": \"VANTAGEM\" }").andExpect(jsonPath("$.ataque.modo").value("NORMAL"));
    }

    @Test
    void incapacitadoNaoAtaca() throws Exception {
        postar(personagem + "/estado/condicoes", pedro, "{ \"condicao\": \"PARALISADO\" }").andExpect(status().isOk());

        rolar("desarmado", "{}").andExpect(status().isUnprocessableContent());
        buscar(personagem + "/ataques", pedro).andExpect(jsonPath("$.incapacitado").value(true));
    }

    @Test
    void longeTemDesvantagemEASegundaMaoNaoSomaOModificador() throws Exception {
        ganhar("machadinha");

        rolar("machadinha", "{ \"jeito\": \"ARREMESSO\", \"longe\": true }")
                .andExpect(jsonPath("$.ataque.modo").value("DESVANTAGEM"));
        dados.proximos(10, 4);
        rolar("machadinha", "{ \"segundaMao\": true }").andExpect(jsonPath("$.danoTotal").value(4));
        rolar("machadinha", "{ \"longe\": true }").andExpect(status().isUnprocessableContent());
        rolar("machadinha", "{ \"jeito\": \"DISPARO\" }").andExpect(status().isUnprocessableContent());
    }

    @Test
    void oGolpeDesarmadoTemDanoFixo() throws Exception {
        dados.proximos(10);
        rolar("desarmado", "{}").andExpect(jsonPath("$.danoTotal").value(3)).andExpect(jsonPath("$.dano", nullValue()));
    }

    @Test
    void aArmaQueEuCrioAtacaComOsEfeitosDelaEContinuaDepoisDeApagada() throws Exception {
        var criada = postar("/api/conteudos?tipo=ITEM", pedro, SABRE).andExpect(status().isCreated())
                .andExpect(jsonPath("$.dados.categoria").value("ARMA"));
        ganhar("proprio-sabre-de-vidro");
        apagar("/api/conteudos/" + ler(criada, "$.id"), pedro).andExpect(status().isNoContent());

        buscar(personagem + "/ataques", pedro)
                .andExpect(jsonPath("$.ataques[0].nome").value("Sabre de Vidro"))
                .andExpect(jsonPath("$.ataques[0].formas[0].bonus").value(5))
                .andExpect(jsonPath("$.ataques[0].formas[0].dano").value("1d6+4"));
    }

    @Test
    void armaMalFeitaVoltaComAExplicacao() throws Exception {
        postar("/api/conteudos?tipo=ITEM", pedro, SABRE.replace("\"1d6\"", "\"bastante\""))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]").value("Expressão inválida: bastante"));
    }

    @Test
    void soODonoVeEAtaca() throws Exception {
        String ana = novoJogador("Ana");
        buscar(personagem + "/ataques", ana).andExpect(status().isForbidden());
        postar(personagem + "/ataques/desarmado/rolagens", ana, "{}").andExpect(status().isForbidden());
        rolar("espada-longa", "{}").andExpect(status().isNotFound());
    }
}
