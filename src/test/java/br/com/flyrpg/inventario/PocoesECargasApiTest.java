package br.com.flyrpg.inventario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Beber poção e gastar as cargas dos itens mágicos. Thorin tem 14 PV. */
class PocoesECargasApiTest extends ApiTest {

    private static final String POCAO = "pocao-de-cura";
    private static final String VARINHA = "varinha-de-misseis-magicos";

    private String pedro;
    private String thorin;

    @BeforeEach
    void criar() throws Exception {
        pedro = novoJogador("Pedro");
        thorin = "/api/personagens/" + criarPersonagem(pedro, THORIN);
    }

    private void ganhar(String codigo, int quantidade) throws Exception {
        postar(thorin + "/inventario/itens", pedro, "{ \"codigo\": \"" + codigo + "\", \"quantidade\": " + quantidade + " }")
                .andExpect(status().isOk());
    }

    private ResultActions beber(String codigo) throws Exception {
        return postar(thorin + "/inventario/itens/" + codigo + "/beber", pedro, "{}");
    }

    private ResultActions cargas(String codigo, int restantes) throws Exception {
        return trocar(thorin + "/inventario/itens/" + codigo + "/cargas", pedro, "{ \"restantes\": " + restantes + " }");
    }

    private void dano(int valor) throws Exception {
        postar(thorin + "/estado/dano", pedro, "{ \"valor\": " + valor + " }").andExpect(status().isOk());
    }

    @Test
    void beberRolaCuraEGastaUma() throws Exception {
        ganhar(POCAO, 2);
        dano(10);
        dados.proximos(3, 1);

        beber(POCAO).andExpect(status().isOk())
                .andExpect(jsonPath("$.rolagem.expressao").value("2d4+2"))
                .andExpect(jsonPath("$.pvRecuperados").value(6))
                .andExpect(jsonPath("$.inventario.itens[0].quantidade").value(1));

        buscar(thorin + "/estado", pedro).andExpect(jsonPath("$.pv.atual").value(10));
        dados.proximos(4, 4);
        beber(POCAO).andExpect(jsonPath("$.pvRecuperados").value(4)) // para no máximo
                .andExpect(jsonPath("$.inventario.itens", hasSize(0)));
        beber(POCAO).andExpect(status().isUnprocessableContent());
    }

    @Test
    void quemEstaCaidoAcordaComAPocao() throws Exception {
        ganhar(POCAO, 1);
        dano(14);
        dados.proximos(1, 1);
        beber(POCAO).andExpect(status().isOk());
        buscar(thorin + "/estado", pedro).andExpect(jsonPath("$.pv.atual").value(4))
                .andExpect(jsonPath("$.condicoes[*].codigo", contains("CAIDO"))); // acorda, mas ainda está no chão
    }

    @Test
    void soSeBebeOQueCuraESoODonoBebe() throws Exception {
        ganhar("tocha", 1);
        beber("tocha").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros", hasItem("Esse item não é uma poção que cura")));
        ganhar(POCAO, 1);
        postar(thorin + "/inventario/itens/" + POCAO + "/beber", novoJogador("Bia"), "{}").andExpect(status().isForbidden());
    }

    @Test
    void aPocaoQueAPessoaCriouTambemCura() throws Exception {
        postar("/api/conteudos?tipo=ITEM", pedro, """
                { "nome": "Chá da Tia", "dados": { "magico": { "tipo": "POCAO", "raridade": "COMUM", "cura": "3" } } }""")
                .andExpect(status().isCreated());
        postar("/api/conteudos?tipo=ITEM", pedro, """
                { "nome": "Ruim", "dados": { "magico": { "tipo": "POCAO", "raridade": "COMUM", "cura": "muito" } } }""")
                .andExpect(status().isUnprocessableContent());
        ganhar("proprio-cha-da-tia", 1);
        dano(5);
        beber("proprio-cha-da-tia").andExpect(jsonPath("$.pvRecuperados").value(3)).andExpect(jsonPath("$.rolagem").value(nullValue()));
    }

    @Test
    void asCargasSeGastamESeAcertam() throws Exception {
        ganhar(VARINHA, 1);
        buscar(thorin + "/inventario", pedro).andExpect(jsonPath("$.itens[0].cargas.restantes").value(7))
                .andExpect(jsonPath("$.itens[0].cargas.total").value(7))
                .andExpect(jsonPath("$.itens[0].cargas.recarga").value("1d6+1"));

        cargas(VARINHA, 2).andExpect(status().isOk()).andExpect(jsonPath("$.itens[0].cargas.restantes").value(2));
        cargas(VARINHA, 8).andExpect(status().isUnprocessableContent());
        cargas(VARINHA, -1).andExpect(status().isUnprocessableContent());
        ganhar("tocha", 1);
        cargas("tocha", 1).andExpect(status().isUnprocessableContent());
        cargas("corda-de-seda", 1).andExpect(status().isNotFound());
    }

    @Test
    void oDescansoLongoRolaARecarga() throws Exception {
        ganhar(VARINHA, 1);
        cargas(VARINHA, 0);
        dados.proximos(3);

        postar(thorin + "/descansos/longo", pedro, "{}").andExpect(status().isOk());

        buscar(thorin + "/inventario", pedro).andExpect(jsonPath("$.itens[0].cargas.restantes").value(4));
        buscar("/api/rolagens", pedro).andExpect(jsonPath("$[0].descricao").value("Recarga: Varinha de Mísseis Mágicos"));
        dados.proximos(6);
        postar(thorin + "/descansos/longo", pedro, "{}").andExpect(status().isOk());
        buscar(thorin + "/inventario", pedro).andExpect(jsonPath("$.itens[0].cargas.restantes").value(7));
    }

    @Test
    void duasIguaisSomamAsCargasEODescansoCurtoNaoRecarrega() throws Exception {
        ganhar(VARINHA, 2);
        cargas(VARINHA, 1).andExpect(jsonPath("$.itens[0].cargas.total").value(14));
        postar(thorin + "/descansos/curto", pedro, "{ \"dados\": 0 }").andExpect(status().isOk());
        buscar(thorin + "/inventario", pedro).andExpect(jsonPath("$.itens[0].cargas.restantes").value(1));
        dados.proximos(2, 3);
        postar(thorin + "/descansos/longo", pedro, "{}").andExpect(status().isOk());
        buscar(thorin + "/inventario", pedro).andExpect(jsonPath("$.itens[0].cargas.restantes").value(8)); // 1 + 2d6+2
    }

    @Test
    void quemNuncaRecarregaFicaComoEsta() throws Exception {
        String joia = banco.queryForObject("select codigo from conteudo where dados #>> '{magico,cargas,total}' = '50' "
                + "and dados #>> '{magico,cargas,recarga}' is null", String.class);
        assertThat(joia).isNotNull();
        ganhar(joia, 1);
        cargas(joia, 40);
        postar(thorin + "/descansos/longo", pedro, "{}").andExpect(status().isOk());
        buscar(thorin + "/inventario", pedro).andExpect(jsonPath("$.itens[0].cargas.restantes").value(40));
    }
}
