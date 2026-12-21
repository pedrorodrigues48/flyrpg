package br.com.flyrpg.campanha;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import java.util.Locale;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConviteApiTest extends ApiTest {

    private String mestre;
    private String jogador;
    private long campanha;
    private String codigo;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        jogador = novoJogador("Pedro");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina Perdida\" }");
        campanha = ((Integer) ler(criada, "$.id")).longValue();
        codigo = ler(criada, "$.codigoDeConvite");
    }

    private void entrar(String token, long personagem) throws Exception {
        postar("/api/convites/" + codigo, token, "{ \"personagemId\": " + personagem + " }")
                .andExpect(status().isOk());
    }

    @Test
    void oJogadorEntraComOPersonagemENaoVeOCodigo() throws Exception {
        long thorin = criarPersonagem(jogador, THORIN);

        buscar("/api/convites/" + codigo.toLowerCase(Locale.ROOT), jogador)
                .andExpect(jsonPath("$.mestre").value("Ana"))
                .andExpect(jsonPath("$.jaParticipo").value(false));
        entrar(jogador, thorin);

        buscar("/api/campanhas/" + campanha, jogador)
                .andExpect(jsonPath("$.meuPapel").value("JOGADOR"))
                .andExpect(jsonPath("$.codigoDeConvite").doesNotExist())
                .andExpect(jsonPath("$.membros[1].personagem.nome").value("Thorin"))
                .andExpect(jsonPath("$.membros[1].personagem.classe").value("Guerreiro"));
    }

    @Test
    void aceitarDuasVezesNaoDuplica() throws Exception {
        long thorin = criarPersonagem(jogador, THORIN);
        entrar(jogador, thorin);
        entrar(jogador, thorin);

        buscar("/api/campanhas/" + campanha, mestre).andExpect(jsonPath("$.membros.length()").value(2));
    }

    @Test
    void naoDaParaEntrarComPersonagemDosOutros() throws Exception {
        long doMestre = criarPersonagem(mestre, THORIN);

        postar("/api/convites/" + codigo, jogador, "{ \"personagemId\": " + doMestre + " }")
                .andExpect(status().isForbidden());
        buscar("/api/campanhas/" + campanha, jogador).andExpect(status().isForbidden());
    }

    @Test
    void oCodigoAntigoParaDeValerQuandoOMestreGeraOutro() throws Exception {
        postar("/api/campanhas/" + campanha + "/convite", jogador, "{}").andExpect(status().isForbidden());
        postar("/api/campanhas/" + campanha + "/convite", mestre, "{}").andExpect(status().isOk());

        buscar("/api/convites/" + codigo, jogador).andExpect(status().isNotFound());
    }

    @Test
    void trocarDePersonagem() throws Exception {
        postar("/api/convites/" + codigo, jogador, "{}").andExpect(status().isOk());
        long elara = criarPersonagem(jogador, ELARA);

        trocar("/api/campanhas/" + campanha + "/personagem", jogador, "{ \"personagemId\": " + elara + " }")
                .andExpect(jsonPath("$.membros[1].personagem.nome").value("Elara"));
        trocar("/api/campanhas/" + campanha + "/personagem", mestre, "{ \"personagemId\": null }")
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void quemSaiOuERemovidoNaoVeMais() throws Exception {
        entrar(jogador, criarPersonagem(jogador, THORIN));
        var vista = buscar("/api/campanhas/" + campanha, mestre);
        int idDoMestre = ler(vista, "$.membros[0].id");
        int idDoJogador = ler(vista, "$.membros[1].id");

        apagar("/api/campanhas/" + campanha + "/membros/" + idDoMestre, jogador).andExpect(status().isForbidden());
        apagar("/api/campanhas/" + campanha + "/membros/" + idDoMestre, mestre)
                .andExpect(status().isUnprocessableContent());
        apagar("/api/campanhas/" + campanha + "/membros/" + idDoJogador, jogador).andExpect(status().isNoContent());

        buscar("/api/campanhas/" + campanha, jogador).andExpect(status().isForbidden());
    }

    @Test
    void apagarOPersonagemDeixaOJogadorNaMesa() throws Exception {
        long thorin = criarPersonagem(jogador, THORIN);
        entrar(jogador, thorin);

        apagar("/api/personagens/" + thorin, jogador).andExpect(status().isNoContent());

        buscar("/api/campanhas/" + campanha, mestre)
                .andExpect(jsonPath("$.membros.length()").value(2))
                .andExpect(jsonPath("$.membros[1].personagem").doesNotExist());
    }
}
