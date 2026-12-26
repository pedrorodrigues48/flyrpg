package br.com.flyrpg.inicio;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A primeira tela: cada um só vê os próprios personagens e as campanhas de que participa. */
class InicioApiTest extends ApiTest {

    private String ana;
    private String pedro;
    private int thorin;

    @BeforeEach
    void montar() throws Exception {
        ana = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        thorin = ler(postar("/api/personagens/prontos/guerreiro", pedro, "{ \"nome\": \"Thorin\" }"), "$.id");
    }

    private int campanha(String nome) throws Exception {
        var criada = postar("/api/campanhas", ana, "{ \"nome\": \"" + nome + "\" }");
        postar("/api/convites/" + ler(criada, "$.codigoDeConvite"), pedro, "{ \"personagemId\": " + thorin + " }")
                .andExpect(status().isOk());
        return ler(criada, "$.id");
    }

    private void sessao(int campanha, String titulo, Instant quando) throws Exception {
        postar("/api/campanhas/" + campanha + "/sessoes", ana, "{ \"titulo\": \"" + titulo + "\", \"agendadaPara\": \""
                + quando + "\", \"notasDoMestre\": \"segredo\" }").andExpect(status().isCreated());
    }

    @Test
    void oCartaoTrazPvMaximoFaixaECampanha() throws Exception {
        int maximo = ler(buscar("/api/personagens/" + thorin + "/ficha", pedro), "$.ficha.pvMaximo");
        buscar("/api/inicio", pedro).andExpect(jsonPath("$.personagens[0].personagemId").value(thorin))
                .andExpect(jsonPath("$.personagens[0].pvMaximo").value(maximo))
                .andExpect(jsonPath("$.personagens[0].faixa").value("CHEIO"))
                .andExpect(jsonPath("$.personagens[0].temRetrato").value(false))
                .andExpect(jsonPath("$.personagens[0].campanhas.length()").value(0))
                .andExpect(jsonPath("$.continuar").doesNotExist());

        campanha("A Mina Perdida");
        buscar("/api/inicio", pedro).andExpect(jsonPath("$.personagens[0].campanhas[0].nome").value("A Mina Perdida"))
                .andExpect(jsonPath("$.continuar.nome").value("A Mina Perdida"))
                .andExpect(jsonPath("$.continuar.personagem").value("Thorin"))
                .andExpect(jsonPath("$.continuar.proxima").doesNotExist());
    }

    @Test
    void continuarEACampanhaDaSessaoMaisProxima() throws Exception {
        int mina = campanha("A Mina Perdida");
        int torre = campanha("Torre de Sal");
        Instant agora = Instant.now();
        sessao(torre, "Longe", agora.plus(Duration.ofDays(9)));
        sessao(torre, "Passou", agora.minus(Duration.ofDays(1)));
        sessao(mina, "Perto", agora.plus(Duration.ofDays(2)));

        buscar("/api/inicio", pedro).andExpect(jsonPath("$.continuar.campanhaId").value(mina))
                .andExpect(jsonPath("$.continuar.meuPapel").value("JOGADOR"))
                .andExpect(jsonPath("$.continuar.proxima.titulo").value("Perto"))
                .andExpect(jsonPath("$.continuar.proxima.notasDoMestre").doesNotExist());

        // A que começou há pouco continua valendo
        sessao(torre, "Agora", agora.minus(Duration.ofHours(1)));
        buscar("/api/inicio", ana).andExpect(jsonPath("$.continuar.proxima.titulo").value("Agora"))
                .andExpect(jsonPath("$.continuar.meuPapel").value("MESTRE"))
                .andExpect(jsonPath("$.continuar.personagem").doesNotExist());
    }

    @Test
    void ninguemVeOQueEDosOutros() throws Exception {
        int mina = campanha("A Mina Perdida");
        sessao(mina, "Perto", Instant.now().plus(Duration.ofDays(2)));

        buscar("/api/inicio", ana).andExpect(jsonPath("$.personagens.length()").value(0));
        buscar("/api/inicio", novoJogador("Caio")).andExpect(jsonPath("$.personagens.length()").value(0))
                .andExpect(jsonPath("$.continuar").doesNotExist());
    }

    @Test
    void aEscolhaDizOQueCadaUmTemEmCadaSistema() throws Exception {
        campanha("A Mina Perdida");
        buscar("/api/inicio/sistemas", pedro)
                .andExpect(jsonPath("$[0].sistema").value("DND_5E")).andExpect(jsonPath("$[0].nome").value("D&D 5e"))
                .andExpect(jsonPath("$[0].personagens").value(1)).andExpect(jsonPath("$[0].campanhas").value(1))
                .andExpect(jsonPath("$[1].sistema").value("OP")).andExpect(jsonPath("$[1].nome").value("OP 1.3"))
                .andExpect(jsonPath("$[1].personagens").value(0)).andExpect(jsonPath("$[1].campanhas").value(0));
        // A mestra tem a campanha, mas o personagem é do outro
        buscar("/api/inicio/sistemas", ana).andExpect(jsonPath("$[0].personagens").value(0))
                .andExpect(jsonPath("$[0].campanhas").value(1));
        buscar("/api/inicio/sistemas", novoJogador("Lia")).andExpect(jsonPath("$[0].campanhas").value(0));
    }

    @Test
    void aCampanhaDeUmSistemaNaoApareceNoOutro() throws Exception {
        campanha("A Mina Perdida");
        buscar("/api/inicio?sistema=OP", pedro).andExpect(status().isOk())
                .andExpect(jsonPath("$.continuar").doesNotExist());
    }
}
