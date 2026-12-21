package br.com.flyrpg.dados;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RolagemApiTest extends ApiTest {

    String pedro;

    @BeforeEach
    void entrar() throws Exception {
        pedro = novoJogador("Pedro");
    }

    @Test
    void rolarDevolveOsDadosEOTotal() throws Exception {
        dados.proximos(17);

        postar("/api/rolagens", pedro, """
                { "expressao": "1d20+5", "descricao": "Ataque com a espada longa" }
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.expressao").value("1d20+5"))
                .andExpect(jsonPath("$.modo").value("NORMAL"))
                .andExpect(jsonPath("$.dados[0].faces").value(20))
                .andExpect(jsonPath("$.dados[0].valor").value(17))
                .andExpect(jsonPath("$.bonus").value(5))
                .andExpect(jsonPath("$.total").value(22))
                .andExpect(jsonPath("$.descricao").value("Ataque com a espada longa"));
    }

    @Test
    void comVantagemRolaDoisD20EFicaComOMaior() throws Exception {
        dados.proximos(4, 19);

        postar("/api/rolagens", pedro, """
                { "expressao": "1d20+2", "modo": "VANTAGEM" }
                """)
                .andExpect(jsonPath("$.dados.length()").value(2))
                .andExpect(jsonPath("$.dados[0].descartado").value(true))
                .andExpect(jsonPath("$.total").value(21));
    }

    @Test
    void avisaQuandoSaiUmVinteNatural() throws Exception {
        dados.proximos(20);

        postar("/api/rolagens", pedro, """
                { "expressao": "1d20" }
                """)
                .andExpect(jsonPath("$.vinteNatural").value(true))
                .andExpect(jsonPath("$.umNatural").value(false));
    }

    @Test
    void expressaoInvalidaDevolve400ComOMotivo() throws Exception {
        postar("/api/rolagens", pedro, """
                { "expressao": "dois dados" }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Expressão inválida: dois dados"));
    }

    @Test
    void vantagemSemD20Devolve400() throws Exception {
        postar("/api/rolagens", pedro, """
                { "expressao": "2d6", "modo": "VANTAGEM" }
                """)
                .andExpect(status().isBadRequest());
    }

    @Test
    void oHistoricoVemDaMaisNovaPraMaisVelha() throws Exception {
        dados.proximos(1, 2, 3);
        for (int i = 0; i < 3; i++) {
            postar("/api/rolagens", pedro, """
                    { "expressao": "1d6" }
                    """);
        }

        buscar("/api/rolagens", pedro)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].total").value(3))
                .andExpect(jsonPath("$[2].total").value(1));
    }

    @Test
    void oHistoricoRespeitaOQuantas() throws Exception {
        for (int i = 0; i < 3; i++) {
            postar("/api/rolagens", pedro, """
                    { "expressao": "1d6" }
                    """);
        }

        buscar("/api/rolagens?quantas=2", pedro).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void cadaUmVeSoAsPropriasRolagens() throws Exception {
        String ana = novoJogador("Ana");
        postar("/api/rolagens", pedro, """
                { "expressao": "1d20" }
                """);

        buscar("/api/rolagens", ana).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void semLoginNaoRola() throws Exception {
        postar("/api/rolagens", null, """
                { "expressao": "1d20" }
                """)
                .andExpect(status().isUnauthorized());
    }
}
