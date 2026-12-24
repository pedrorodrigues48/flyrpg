package br.com.flyrpg.calendario;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CalendarioApiTest extends ApiTest {

    private static final String MUNDO = """
            { "meses": [{ "nome": "Degelo", "dias": 10 }, { "nome": "Brasa", "dias": 12 }], "semana": ["Um", "Dois", "Três"],
              "hoje": { "ano": 5, "mes": 1, "dia": 9 } }
            """;

    private String mestre;
    private String pedro;
    private String url;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina\" }");
        postar("/api/convites/" + ler(criada, "$.codigoDeConvite"), pedro, "{}").andExpect(status().isOk());
        url = "/api/campanhas/" + ler(criada, "$.id") + "/calendario";
    }

    @Test
    void oMestreMontaEPassaOsDias() throws Exception {
        buscar(url, mestre).andExpect(jsonPath("$.montado").value(false)).andExpect(jsonPath("$.meses.length()").value(12));
        postar(url + "/avanco", mestre, "{ \"dias\": 1 }").andExpect(status().isNotFound());
        trocar(url, mestre, MUNDO).andExpect(status().isOk()).andExpect(jsonPath("$.montado").value(true));
        postar(url + "/avanco", mestre, "{ \"dias\": 3 }").andExpect(status().isOk())
                .andExpect(jsonPath("$.hoje.mes").value(2)).andExpect(jsonPath("$.hoje.dia").value(2))
                .andExpect(jsonPath("$.vendo.nome").value("Brasa")).andExpect(jsonPath("$.vendo.proximo.ano").value(6));
        // Passaram 4 anos de 22 dias, um mês de 10 e 1 dia: 99, múltiplo de 3
        buscar(url, pedro).andExpect(jsonPath("$.hojeEscrito").value("Um, 2 de Brasa de 5"));
        buscar(url + "?ano=5&mes=3", pedro).andExpect(status().isUnprocessableContent());
    }

    @Test
    void oJogadorSoRecebeANotaRevelada() throws Exception {
        trocar(url, mestre, MUNDO).andExpect(status().isOk());
        String nota = "{ \"data\": { \"ano\": 5, \"mes\": 1, \"dia\": 10 }, \"texto\": \"%s\", \"revelada\": %s }";
        postar(url + "/notas", mestre, nota.formatted("Eclipse", "true")).andExpect(status().isNoContent());
        postar(url + "/notas", mestre, nota.formatted("O culto ataca", "false")).andExpect(status().isNoContent());
        buscar(url, mestre).andExpect(jsonPath("$.notas.length()").value(2));
        buscar(url, pedro).andExpect(jsonPath("$.notas.length()").value(1)).andExpect(jsonPath("$.notas[0].texto").value("Eclipse"));

        int id = ler(buscar(url, mestre), "$.notas[1].id");
        trocar(url + "/notas/" + id, mestre, nota.formatted("O culto atacou", "true")).andExpect(status().isNoContent());
        buscar(url, pedro).andExpect(jsonPath("$.notas.length()").value(2));
        apagar(url + "/notas/" + id, mestre).andExpect(status().isNoContent());
        buscar(url, pedro).andExpect(jsonPath("$.notas.length()").value(1));
    }

    @Test
    void soOMestreMexe() throws Exception {
        trocar(url, pedro, MUNDO).andExpect(status().isForbidden());
        trocar(url, mestre, MUNDO).andExpect(status().isOk());
        postar(url + "/avanco", pedro, "{ \"dias\": 1 }").andExpect(status().isForbidden());
        postar(url + "/notas", pedro, "{ \"data\": { \"ano\": 5, \"mes\": 1, \"dia\": 1 }, \"texto\": \"x\" }").andExpect(status().isForbidden());
        buscar(url, novoJogador("Caio")).andExpect(status().isForbidden());
    }
}
