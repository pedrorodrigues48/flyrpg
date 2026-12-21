package br.com.flyrpg.compendio;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.lessThanOrEqualTo;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.Test;

/** O compêndio abre sem login: todos estes testes chamam sem token. */
class CompendioApiTest extends ApiTest {

    @Test
    void asRacasDoSrd() throws Exception {
        buscar("/api/compendio/racas", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(9))
                .andExpect(jsonPath("$[0].codigo").value("anao-da-colina"))
                .andExpect(jsonPath("$[0].bonusDeAtributo.CONSTITUICAO").value(2));
    }

    @Test
    void asDozeClassesComSuasPericias() throws Exception {
        buscar("/api/compendio/classes", null)
                .andExpect(jsonPath("$.length()").value(12))
                .andExpect(jsonPath("$[*].codigo", hasItem("guerreiro")));
    }

    @Test
    void osAntecedentesEAsPericias() throws Exception {
        buscar("/api/compendio/antecedentes", null).andExpect(jsonPath("$[0].nome").value("Acólito"));
        buscar("/api/compendio/pericias", null).andExpect(jsonPath("$.length()").value(18));
    }

    @Test
    void osItensVemComOPesoEmQuilosPorPadrao() throws Exception {
        buscar("/api/compendio/itens", null)
                .andExpect(jsonPath("$[?(@.codigo == 'cota-de-malha')].peso", hasItem(27.5)))
                .andExpect(jsonPath("$[?(@.codigo == 'corda-de-canhamo')].preco.moeda", hasItem("PO")));
    }

    @Test
    void asMagiasFiltradasPorClasseECirculo() throws Exception {
        buscar("/api/compendio/magias?classe=mago&circuloMaximo=1", null)
                .andExpect(jsonPath("$[*].codigo", hasItem("misseis-magicos")))
                .andExpect(jsonPath("$[*].circulo", everyItem(lessThanOrEqualTo(1))))
                .andExpect(jsonPath("$[*].classes", everyItem(hasItem("mago"))));
    }

    @Test
    void asCondicoes() throws Exception {
        buscar("/api/compendio/condicoes", null)
                .andExpect(jsonPath("$.length()").value(14))
                .andExpect(jsonPath("$[?(@.codigo == 'ENVENENADO')].nome", hasItem("Envenenado")));
    }
}
