package br.com.flyrpg.criacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import br.com.flyrpg.regras.dnd5e.Classe;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

class ProntosApiTest extends ApiTest {

    private String pedro;

    @BeforeEach
    void entrar() throws Exception {
        pedro = novoJogador("Pedro");
    }

    private long pronto(String codigo) throws Exception {
        Integer id = ler(postar("/api/personagens/prontos/" + codigo, pedro, "{}").andExpect(status().isCreated()), "$.id");
        return id.longValue();
    }

    @Test
    void temUmDeCadaClasse() throws Exception {
        buscar("/api/compendio/personagens-prontos", pedro).andExpect(jsonPath("$[*].codigo",
                containsInAnyOrder(Classes.todas().stream().map(Classe::codigo).toArray())));
    }

    @Test
    void todosSaemProntosParaJogar() throws Exception {
        List<String> codigos = ler(buscar("/api/compendio/personagens-prontos", pedro), "$[*].codigo");
        for (String codigo : codigos) {
            String url = "/api/personagens/" + pronto(codigo);
            ResultActions caracteristicas = buscar(url + "/caracteristicas", pedro);
            assertThat(ProntosApiTest.<List<String>>ler(caracteristicas, "$.pendencias")).as(codigo).isEmpty();

            ResultActions saberes = buscar(url + "/saberes", pedro);
            assertThat(ProntosApiTest.<Integer>ler(saberes, "$.idiomasFaltando")).as("idiomas: " + codigo).isZero();
            assertThat(ProntosApiTest.<Integer>ler(saberes, "$.ferramentasFaltando")).as("ferramentas: " + codigo).isZero();

            ResultActions ficha = buscar(url + "/ficha", pedro);
            assertThat(ProntosApiTest.<Integer>ler(ficha, "$.personagem.pvAtual")).as("PV cheio: " + codigo)
                    .isEqualTo(ProntosApiTest.<Integer>ler(ficha, "$.ficha.pvMaximo"));

            ResultActions magias = buscar(url + "/magias", pedro);
            if (magias.andReturn().getResponse().getStatus() == 200) {
                assertThat(ProntosApiTest.<List<?>>ler(magias, "$.truques")).as("truques: " + codigo)
                        .hasSize(ler(magias, "$.limiteDeTruques"));
                assertThat(ProntosApiTest.<List<?>>ler(magias, "$.magias")).as("magias: " + codigo)
                        .hasSize(ler(magias, "$.limiteDeMagias"));
            }
            // Alguma coisa para bater, sem falar no ataque desarmado
            assertThat(ProntosApiTest.<List<?>>ler(buscar(url + "/inventario", pedro), "$.itens")).as("itens: " + codigo).hasSizeGreaterThan(3);
        }
        buscar("/api/personagens", pedro).andExpect(jsonPath("$", hasSize(codigos.size())));
    }

    @Test
    void daParaTrocarONome() throws Exception {
        postar("/api/personagens/prontos/guerreiro", pedro, "{ \"nome\": \"Anselmo\" }")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.nome").value("Anselmo"));
        postar("/api/personagens/prontos/guerreiro", pedro, "{ \"nome\": \"%s\" }".formatted("x".repeat(61)))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void oQueNaoExisteEh404ESemContaEh401() throws Exception {
        postar("/api/personagens/prontos/astronauta", pedro, "{}").andExpect(status().isNotFound());
        postar("/api/personagens/prontos/mago", null, "{}").andExpect(status().isUnauthorized());
    }
}
