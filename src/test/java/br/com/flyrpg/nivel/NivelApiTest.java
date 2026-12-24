package br.com.flyrpg.nivel;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NivelApiTest extends ApiTest {

    String pedro;
    long thorin;

    @BeforeEach
    void criarThorin() throws Exception {
        pedro = novoJogador("Pedro");
        thorin = criarPersonagem(pedro, THORIN);
    }

    String subir() {
        return "/api/personagens/" + thorin + "/subir-de-nivel";
    }

    @Test
    void subirPelaMediaGanhaMetadeDoDadoMaisUmMaisCon() throws Exception {
        // d10 do Guerreiro: 6 de média, +3 de CON, +1 do Anão da Colina = 10
        postar(subir(), pedro, """
                { "metodoDePv": "MEDIA" }
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nivel").value(2))
                .andExpect(jsonPath("$.pvDoDado").value(6))
                .andExpect(jsonPath("$.pvGanhos").value(10))
                .andExpect(jsonPath("$.pvMaximoDepois").value(24))
                .andExpect(jsonPath("$.personagem.pvAtual").value(24))
                .andExpect(jsonPath("$.ganhos", hasItem("Surto de Ação (1 uso)")));
    }

    @Test
    void rolandoQuemRolaODadoEhOServidor() throws Exception {
        dados.proximos(9);

        postar(subir(), pedro, """
                { "metodoDePv": "ROLAGEM" }
                """)
                .andExpect(jsonPath("$.pvDoDado").value(9))
                .andExpect(jsonPath("$.pvGanhos").value(13));
    }

    @Test
    void oNivelNovoFicaGuardadoNaFicha() throws Exception {
        postar(subir(), pedro, """
                { "metodoDePv": "MEDIA" }
                """);

        buscar("/api/personagens/" + thorin + "/ficha", pedro)
                .andExpect(jsonPath("$.ficha.nivel").value(2))
                .andExpect(jsonPath("$.ficha.pvMaximo").value(24));
    }

    @Test
    void noNivel4OAumentoDeAtributoEhObrigatorio() throws Exception {
        for (int i = 0; i < 2; i++) {
            postar(subir(), pedro, """
                    { "metodoDePv": "MEDIA" }
                    """).andExpect(status().isOk());
        }

        postar(subir(), pedro, """
                { "metodoDePv": "MEDIA" }
                """)
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]").value(
                        "No nível 4 a classe dá Aumento de Valor de Atributo: escolha +2 em um atributo, +1 em dois ou um talento"));

        postar(subir(), pedro, """
                { "metodoDePv": "MEDIA", "aumento": { "FORCA": 1, "CONSTITUICAO": 1 } }
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.personagem.atributos.forca").value(16))
                .andExpect(jsonPath("$.personagem.atributos.constituicao").value(17));
    }

    @Test
    void semEscolherOMetodoDePvDevolve422() throws Exception {
        postar(subir(), pedro, "{}")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]").value("Escolha como ganhar PV: média ou rolagem"));
    }

    @Test
    void naoSobeOPersonagemDosOutros() throws Exception {
        postar(subir(), novoJogador("Ana"), """
                { "metodoDePv": "MEDIA" }
                """)
                .andExpect(status().isForbidden());
    }
}
