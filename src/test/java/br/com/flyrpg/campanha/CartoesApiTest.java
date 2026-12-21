package br.com.flyrpg.campanha;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Os cartões dos personagens na tela da campanha. */
class CartoesApiTest extends ApiTest {

    /** Só a assinatura de um PNG: é o que o servidor confere. */
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1a, '\n', 0, 0, 0, 0};

    private String mestre;
    private String pedro;
    private String bia;
    private long campanha;
    private long thorin;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        bia = novoJogador("Bia");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina Perdida\" }");
        campanha = ((Integer) ler(criada, "$.id")).longValue();
        String codigo = ler(criada, "$.codigoDeConvite");
        thorin = criarPersonagem(pedro, THORIN);
        postar("/api/convites/" + codigo, pedro, "{ \"personagemId\": " + thorin + " }")
                .andExpect(status().isOk());
        postar("/api/convites/" + codigo, bia, "{}").andExpect(status().isOk());
    }

    @Test
    void oMestreEODonoVeemOsNumeros() throws Exception {
        postar("/api/personagens/" + thorin + "/estado/dano", pedro, "{ \"valor\": 9 }").andExpect(status().isOk());

        for (String token : new String[] {mestre, pedro}) {
            buscar("/api/campanhas/" + campanha, token)
                    .andExpect(jsonPath("$.membros[1].personagem.pv.atual").value(5))
                    .andExpect(jsonPath("$.membros[1].personagem.pv.maximo").value(14))
                    .andExpect(jsonPath("$.membros[1].personagem.pv.faixa").value("BAIXO"))
                    .andExpect(jsonPath("$.membros[1].personagem.classeDeArmadura").value(10));
        }
    }

    @Test
    void osOutrosJogadoresSoVeemAFaixaEAsCondicoes() throws Exception {
        postar("/api/personagens/" + thorin + "/estado/condicoes", pedro, "{ \"condicao\": \"ENVENENADO\" }")
                .andExpect(status().isOk());

        buscar("/api/campanhas/" + campanha, bia)
                .andExpect(jsonPath("$.membros[1].personagem.pv.faixa").value("CHEIO"))
                .andExpect(jsonPath("$.membros[1].personagem.pv.atual").doesNotExist())
                .andExpect(jsonPath("$.membros[1].personagem.pv.maximo").doesNotExist())
                .andExpect(jsonPath("$.membros[1].personagem.pv.temporarios").doesNotExist())
                .andExpect(jsonPath("$.membros[1].personagem.condicoes[0]").value("Envenenado"));
    }

    @Test
    void aMesaVeORetratoMasQuemEstaForaNao() throws Exception {
        String retrato = "/api/campanhas/" + campanha + "/membros/" + idDoPedro() + "/retrato";
        buscar(retrato, bia).andExpect(status().isNoContent());

        api.perform(put("/api/personagens/" + thorin + "/retrato")
                        .header("Authorization", "Bearer " + pedro)
                        .contentType("image/png").content(PNG))
                .andExpect(status().isNoContent());

        buscar(retrato, bia).andExpect(content().bytes(PNG));
        buscar("/api/campanhas/" + campanha, bia).andExpect(jsonPath("$.membros[1].personagem.temRetrato").value(true));
        buscar(retrato, novoJogador("Caio")).andExpect(status().isForbidden());
    }

    private int idDoPedro() throws Exception {
        return ler(buscar("/api/campanhas/" + campanha, mestre), "$.membros[1].id");
    }
}
