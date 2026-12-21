package br.com.flyrpg.agenda;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A agenda da mesa. */
class AgendaApiTest extends ApiTest {

    private String ana;
    private String pedro;
    private String intruso;
    private String url;

    @BeforeEach
    void montarAMesa() throws Exception {
        ana = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        intruso = novoJogador("Intruso");
        var criada = postar("/api/campanhas", ana, "{ \"nome\": \"A Mina Perdida\" }");
        long campanha = ((Integer) ler(criada, "$.id")).longValue();
        postar("/api/convites/" + ler(criada, "$.codigoDeConvite"), pedro, "{}").andExpect(status().isOk());
        url = "/api/campanhas/" + campanha + "/agenda";
    }

    @Test
    void cadaUmMarcaOsSeusHorariosETodosVeemOResumo() throws Exception {
        trocar(url, ana, """
                { "horarios": [ { "dia": "FRIDAY", "periodo": "NOITE" }, { "dia": "SATURDAY", "periodo": "TARDE" } ] }
                """).andExpect(status().isOk());
        trocar(url, pedro, """
                { "horarios": [ { "dia": "FRIDAY", "periodo": "NOITE" } ] }
                """).andExpect(status().isOk())
                .andExpect(jsonPath("$.meus.length()").value(1));

        buscar(url, ana)
                .andExpect(jsonPath("$.totalDeMembros").value(2))
                .andExpect(jsonPath("$.meus.length()").value(2))
                .andExpect(jsonPath("$.celulas[0].horario.dia").value("FRIDAY"))
                .andExpect(jsonPath("$.celulas[0].quem[0]").value("Ana"))
                .andExpect(jsonPath("$.celulas[0].quem[1]").value("Pedro"))
                .andExpect(jsonPath("$.celulas[0].todos").value(true))
                .andExpect(jsonPath("$.melhores.length()").value(1))
                .andExpect(jsonPath("$.melhores[0].periodo").value("NOITE"));
    }

    @Test
    void marcarDeNovoSubstituiOQueTinha() throws Exception {
        trocar(url, ana, "{ \"horarios\": [ { \"dia\": \"MONDAY\", \"periodo\": \"MANHA\" } ] }");
        trocar(url, ana, "{ \"horarios\": [ { \"dia\": \"SUNDAY\", \"periodo\": \"NOITE\" }, "
                + "{ \"dia\": \"SUNDAY\", \"periodo\": \"NOITE\" } ] }").andExpect(status().isOk());

        buscar(url, ana)
                .andExpect(jsonPath("$.meus.length()").value(1))
                .andExpect(jsonPath("$.meus[0].dia").value("SUNDAY"));
    }

    @Test
    void enviarListaVaziaLimpaOsHorarios() throws Exception {
        trocar(url, ana, "{ \"horarios\": [ { \"dia\": \"MONDAY\", \"periodo\": \"MANHA\" } ] }");
        trocar(url, ana, "{ \"horarios\": [] }").andExpect(status().isOk());

        buscar(url, ana).andExpect(jsonPath("$.celulas.length()").value(0))
                .andExpect(jsonPath("$.melhores.length()").value(0));
    }

    @Test
    void ninguemMexeNosHorariosDeOutraPessoa() throws Exception {
        trocar(url, ana, "{ \"horarios\": [ { \"dia\": \"MONDAY\", \"periodo\": \"MANHA\" } ] }");
        trocar(url, pedro, "{ \"horarios\": [] }");

        buscar(url, ana).andExpect(jsonPath("$.meus.length()").value(1));
    }

    @Test
    void quemNaoEDaMesaNaoVeNemMarca() throws Exception {
        buscar(url, intruso).andExpect(status().isForbidden());
        trocar(url, intruso, "{ \"horarios\": [] }").andExpect(status().isForbidden());
    }

    @Test
    void diaOuPeriodoInvalidoERecusado() throws Exception {
        trocar(url, ana, "{ \"horarios\": [ { \"dia\": \"FUNDAY\", \"periodo\": \"NOITE\" } ] }")
                .andExpect(status().isBadRequest());
        trocar(url, ana, "{ \"horarios\": [ { \"dia\": \"MONDAY\" } ] }").andExpect(status().isBadRequest());
        trocar(url, ana, "{}").andExpect(status().isBadRequest());
    }
}
