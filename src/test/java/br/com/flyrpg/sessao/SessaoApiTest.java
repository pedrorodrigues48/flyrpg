package br.com.flyrpg.sessao;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Agenda e registro das sessões. */
class SessaoApiTest extends ApiTest {

    private String mestre;
    private String pedro;
    private long campanha;
    private String url;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina Perdida\" }");
        campanha = ((Integer) ler(criada, "$.id")).longValue();
        postar("/api/convites/" + ler(criada, "$.codigoDeConvite"), pedro, "{}").andExpect(status().isOk());
        url = "/api/campanhas/" + campanha + "/sessoes";
    }

    @Test
    void oMestreCriaEOJogadorSoVeOResumo() throws Exception {
        postar(url, mestre, """
                { "titulo": "Sessão 1", "agendadaPara": "2026-12-28T22:00:00Z",
                  "resumo": "Chegaram em Pedravila.", "notasDoMestre": "O ferreiro é o vilão." }
                """).andExpect(status().isCreated())
                .andExpect(jsonPath("$.notasDoMestre").value("O ferreiro é o vilão."));

        buscar(url, mestre).andExpect(jsonPath("$[0].notasDoMestre").value("O ferreiro é o vilão."));
        buscar(url, pedro)
                .andExpect(jsonPath("$[0].titulo").value("Sessão 1"))
                .andExpect(jsonPath("$[0].resumo").value("Chegaram em Pedravila."))
                .andExpect(jsonPath("$[0].notasDoMestre").doesNotExist());
    }

    @Test
    void jogadorNaoCriaEditaNemApaga() throws Exception {
        postar(url, pedro, "{ \"titulo\": \"Minha sessão\" }").andExpect(status().isForbidden());

        long id = ((Integer) ler(postar(url, mestre, "{ \"titulo\": \"Sessão 1\" }"), "$.id")).longValue();
        trocar(url + "/" + id, pedro, "{ \"titulo\": \"Trocada\" }").andExpect(status().isForbidden());
        apagar(url + "/" + id, pedro).andExpect(status().isForbidden());
    }

    @Test
    void oMestreEditaEApaga() throws Exception {
        long id = ((Integer) ler(postar(url, mestre, "{ \"titulo\": \"Sessão 1\" }"), "$.id")).longValue();

        trocar(url + "/" + id, mestre, "{ \"titulo\": \"Sessão 1 (revista)\", \"resumo\": \"Foi boa.\" }")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Sessão 1 (revista)"))
                .andExpect(jsonPath("$.resumo").value("Foi boa."));

        apagar(url + "/" + id, mestre).andExpect(status().isNoContent());
        buscar(url, mestre).andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void asMaisNovasVemPrimeiroEAsSemDataPorUltimo() throws Exception {
        postar(url, mestre, "{ \"titulo\": \"Sem data\" }");
        postar(url, mestre, "{ \"titulo\": \"Antiga\", \"agendadaPara\": \"2026-01-10T20:00:00Z\" }");
        postar(url, mestre, "{ \"titulo\": \"Nova\", \"agendadaPara\": \"2026-12-10T20:00:00Z\" }");

        buscar(url, mestre)
                .andExpect(jsonPath("$[0].titulo").value("Nova"))
                .andExpect(jsonPath("$[1].titulo").value("Antiga"))
                .andExpect(jsonPath("$[2].titulo").value("Sem data"));
    }

    @Test
    void quemNaoParticipaNaoVeNada() throws Exception {
        buscar(url, novoJogador("Caio")).andExpect(status().isForbidden());
    }

    @Test
    void tituloEObrigatorioEAcampanhaApagadaLevaAsSessoes() throws Exception {
        postar(url, mestre, "{ \"titulo\": \"  \" }").andExpect(status().isBadRequest());

        postar(url, mestre, "{ \"titulo\": \"Sessão 1\" }");
        apagar("/api/campanhas/" + campanha, mestre).andExpect(status().isNoContent());
        org.junit.jupiter.api.Assertions.assertEquals(0,
                banco.queryForObject("select count(*) from sessao", Integer.class));
    }

    @Test
    void naUltimaSessaoMostraAMaisRecenteQueJaFoiETemResumo() throws Exception {
        buscar(url + "/ultima", pedro).andExpect(status().isNoContent());
        postar(url, mestre, "{ \"titulo\": \"Antiga\", \"agendadaPara\": \"2020-01-10T20:00:00Z\", \"resumo\": \"Partiram.\" }");
        postar(url, mestre, "{ \"titulo\": \"Recente\", \"agendadaPara\": \"2021-01-10T20:00:00Z\", \"resumo\": \"Chegaram.\", \"notasDoMestre\": \"segredo\" }");
        postar(url, mestre, "{ \"titulo\": \"Sem resumo\", \"agendadaPara\": \"2022-01-10T20:00:00Z\" }");
        postar(url, mestre, "{ \"titulo\": \"Futura\", \"agendadaPara\": \"2099-01-10T20:00:00Z\", \"resumo\": \"Plano.\" }");
        buscar(url + "/ultima", pedro).andExpect(jsonPath("$.titulo").value("Recente"))
                .andExpect(jsonPath("$.notasDoMestre").doesNotExist());
    }

    @Test
    void oRascunhoSoTrazOQueAMesaJaViuNaqueleDia() throws Exception {
        String mesa = "/api/campanhas/" + campanha;
        postar(mesa + "/wiki", mestre, "{ \"tipo\": \"NPC\", \"titulo\": \"Osk, o ferreiro\", \"revelada\": true }").andExpect(status().isCreated());
        postar(mesa + "/wiki", mestre, "{ \"tipo\": \"NPC\", \"titulo\": \"O traidor\", \"revelada\": false }").andExpect(status().isCreated());
        postar(mesa + "/bau/colocar", mestre, "{ \"descricao\": \"Covil\", \"po\": 30 }").andExpect(status().isOk());
        int hoje = ler(postar(url, mestre, "{ \"titulo\": \"Hoje\" }"), "$.id");
        int antiga = ler(postar(url, mestre, "{ \"titulo\": \"Antiga\", \"agendadaPara\": \"2020-01-10T20:00:00Z\" }"), "$.id");

        buscar(url + "/" + hoje + "/rascunho", mestre).andExpect(jsonPath("$.texto")
                .value("Na wiki: Osk, o ferreiro.\nBaú do grupo: 30 po (Covil)."));
        buscar(url + "/" + antiga + "/rascunho", mestre).andExpect(jsonPath("$.texto").value(""));
        buscar(url + "/" + hoje + "/rascunho", pedro).andExpect(status().isForbidden());
    }
}
