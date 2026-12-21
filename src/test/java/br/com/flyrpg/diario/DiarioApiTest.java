package br.com.flyrpg.diario;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DiarioApiTest extends ApiTest {

    String pedro;
    long thorin;
    String diario;

    @BeforeEach
    void criarThorin() throws Exception {
        pedro = novoJogador("Pedro");
        thorin = criarPersonagem(pedro, THORIN);
        diario = "/api/personagens/" + thorin + "/diario";
    }

    long escrever(String titulo, String texto) throws Exception {
        Integer id = ler(postar(diario, pedro, """
                { "titulo": "%s", "texto": "%s" }
                """.formatted(titulo, texto)).andExpect(status().isCreated()), "$.id");
        return id;
    }

    @Test
    void escreverEListarDaMaisNovaPraMaisVelha() throws Exception {
        escrever("Sessão 1", "Chegamos em Pedravila.");
        escrever("Sessão 2", "O ferreiro esconde alguma coisa.");

        buscar(diario, pedro)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].titulo").value("Sessão 2"))
                .andExpect(jsonPath("$[1].texto").value("Chegamos em Pedravila."));
    }

    @Test
    void reescreverTrocaOTextoEGuardaAHora() throws Exception {
        long sessao = escrever("Sessão 1", "Rascunho");

        trocar(diario + "/" + sessao, pedro, """
                { "titulo": "Sessão 1: Pedravila", "texto": "Texto passado a limpo." }
                """)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.titulo").value("Sessão 1: Pedravila"))
                .andExpect(jsonPath("$.atualizadoEm").exists());

        buscar(diario + "/" + sessao, pedro).andExpect(jsonPath("$.texto").value("Texto passado a limpo."));
    }

    @Test
    void apagarTiraDoDiario() throws Exception {
        long sessao = escrever("Sessão 1", "Rascunho");

        apagar(diario + "/" + sessao, pedro).andExpect(status().isNoContent());

        buscar(diario + "/" + sessao, pedro).andExpect(status().isNotFound());
    }

    @Test
    void semTituloDevolve400() throws Exception {
        postar(diario, pedro, """
                { "titulo": "  ", "texto": "sem título" }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.titulo").value("Dê um título à anotação"));
    }

    @Test
    void aAnotacaoDeOutroPersonagemNaoApareceNesteDiario() throws Exception {
        long sessao = escrever("Sessão 1", "Do Thorin");
        long elara = criarPersonagem(pedro, ELARA);

        buscar("/api/personagens/" + elara + "/diario/" + sessao, pedro).andExpect(status().isNotFound());
    }

    @Test
    void oDiarioDosOutrosEhProibido() throws Exception {
        buscar(diario, novoJogador("Ana")).andExpect(status().isForbidden());
    }
}
