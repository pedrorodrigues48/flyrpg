package br.com.flyrpg.ataque;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Um Paladino de 2º nível tem dois espaços de 1º círculo. */
class DestruicaoDivinaApiTest extends ApiTest {

    private String pedro;
    private String paladino;

    @BeforeEach
    void criar() throws Exception {
        pedro = novoJogador("Pedro");
        paladino = "/api/personagens/" + criarPersonagem(pedro, THORIN.replace("guerreiro", "paladino")
                .replace("\"PERCEPCAO\"", "\"PERSUASAO\""));
        for (String arma : new String[] {"espada-longa", "arco-longo", "machadinha"}) {
            postar(paladino + "/inventario/itens", pedro, "{ \"codigo\": \"" + arma + "\" }").andExpect(status().isOk());
        }
    }

    private void subir() throws Exception {
        postar(paladino + "/subir-de-nivel", pedro, "{ \"metodoDePv\": \"MEDIA\" }").andExpect(status().isOk());
    }

    private ResultActions destruir(String arma, String pedido) throws Exception {
        return postar(paladino + "/ataques/" + arma + "/destruicao-divina", pedro, pedido);
    }

    @Test
    void gastaOEspacoERolaOsDados() throws Exception {
        subir();
        buscar(paladino + "/ataques", pedro).andExpect(jsonPath("$.destruicaoDivina[0].disponiveis").value(2))
                .andExpect(jsonPath("$.destruicaoDivina[0].dano").value("2d8"));
        dados.proximos(5, 6);
        destruir("espada-longa", "{ \"circulo\": 1 }").andExpect(status().isCreated())
                .andExpect(jsonPath("$.descricao").value("Destruição Divina: Espada longa")).andExpect(jsonPath("$.total").value(11));

        dados.proximos(1, 1, 1, 1, 1, 1);
        destruir("espada-longa", "{ \"circulo\": 1, \"mortoVivoOuInfero\": true, \"critico\": true }")
                .andExpect(jsonPath("$.expressao").value("6d8"));

        destruir("espada-longa", "{ \"circulo\": 1 }").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros", hasItem("Os espaços de 1º círculo acabaram")));
        buscar(paladino + "/ataques", pedro).andExpect(jsonPath("$.destruicaoDivina.length()").value(0));
    }

    @Test
    void soComArmaCorpoACorpo() throws Exception {
        subir();
        String erro = "Destruição Divina pede um acerto com arma corpo a corpo";
        destruir("arco-longo", "{ \"circulo\": 1 }").andExpect(jsonPath("$.erros", contains(erro)));
        destruir("machadinha", "{ \"circulo\": 1, \"jeito\": \"ARREMESSO\" }").andExpect(jsonPath("$.erros", contains(erro)));
        buscar(paladino + "/ataques", pedro)
                .andExpect(jsonPath("$.ataques[?(@.codigo == 'machadinha')].jeitosDaDestruicao[*]").value("CORPO_A_CORPO"))
                .andExpect(jsonPath("$.ataques[?(@.codigo == 'desarmado')].jeitosDaDestruicao[*]").isEmpty());
        destruir("desarmado", "{ \"circulo\": 1 }").andExpect(jsonPath("$.erros", contains(erro)));
        buscar(paladino + "/ataques", pedro).andExpect(jsonPath("$.destruicaoDivina[0].disponiveis").value(2));
    }

    @Test
    void noPrimeiroNivelAindaNaoTem() throws Exception {
        buscar(paladino + "/ataques", pedro).andExpect(jsonPath("$.destruicaoDivina").value(nullValue()));
        destruir("espada-longa", "{ \"circulo\": 1 }").andExpect(status().isUnprocessableContent());
    }
}
