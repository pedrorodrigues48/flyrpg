package br.com.flyrpg.criacao;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CriacaoApiTest extends ApiTest {

    private String pedro;

    @BeforeEach
    void entrar() throws Exception {
        pedro = novoJogador("Pedro");
    }

    @Test
    void oPersonagemNasceComAsCoisasEVestido() throws Exception {
        long thorin = criarPersonagem(pedro, CriacaoController.EXEMPLO_THORIN);

        buscar("/api/personagens/" + thorin + "/inventario", pedro)
                .andExpect(jsonPath("$.itens[*].codigo", containsInAnyOrder("cota-de-malha", "machado-de-batalha", "escudo",
                        "machadinha", "pacote-de-explorador-de-masmorras", "roupas-comuns", "algibeira", "amuleto-sagrado")))
                .andExpect(jsonPath("$.itens[?(@.codigo == 'machadinha')].quantidade").value(2))
                .andExpect(jsonPath("$.bolsa.po").value(15));
        // Cota de malha 16 + escudo 2
        buscar("/api/personagens/" + thorin + "/ficha", pedro).andExpect(jsonPath("$.ficha.classeDeArmadura").value(18));
    }

    @Test
    void semEquipamentoComecaDeMochilaVazia() throws Exception {
        long elara = criarPersonagem(pedro, ELARA);
        buscar("/api/personagens/" + elara + "/inventario", pedro).andExpect(jsonPath("$.itens", hasSize(0)))
                .andExpect(jsonPath("$.bolsa.po").value(0));
    }

    @Test
    void escolhaErradaNaoCriaNada() throws Exception {
        postar("/api/personagens", pedro, CriacaoController.EXEMPLO_THORIN.replace("machado-de-batalha", "placas"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros", hasItem("Escolha uma arma marcial da lista")));
        buscar("/api/personagens", pedro).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void oAntecedenteDeAlguemNaoTemLista() throws Exception {
        postar("/api/conteudos?tipo=ANTECEDENTE", pedro, """
                { "nome": "Faroleira", "dados": { "pericias": ["SOBREVIVENCIA", "INVESTIGACAO"] } }""").andExpect(status().isCreated());
        long id = criarPersonagem(pedro, CriacaoController.EXEMPLO_THORIN.replace("\"acolito\"", "\"proprio-faroleira\"")
                .replace("[ { \"opcao\": 0, \"livres\": [\"amuleto-sagrado\"] } ]", "[]"));
        buscar("/api/personagens/" + id + "/inventario", pedro).andExpect(jsonPath("$.bolsa.po").value(0))
                .andExpect(jsonPath("$.itens", hasSize(5)));
        buscar("/api/compendio/equipamento-inicial/proprio-faroleira", null).andExpect(status().isNotFound());
    }

    @Test
    void oCompendioMostraAsOpcoesComOsNomes() throws Exception {
        buscar("/api/compendio/equipamento-inicial/guerreiro", null).andExpect(status().isOk())
                .andExpect(jsonPath("$.equipamento.escolhas", hasSize(4)))
                .andExpect(jsonPath("$.equipamento.escolhas[1][1].livre.nome").value("2 armas marciais"))
                .andExpect(jsonPath("$.nomes['cota-de-malha']").value("Cota de Malha"));
    }
}
