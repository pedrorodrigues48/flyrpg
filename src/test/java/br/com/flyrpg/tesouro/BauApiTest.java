package br.com.flyrpg.tesouro;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** O baú do grupo e o sorteio de tesouro. */
class BauApiTest extends ApiTest {

    private String mestre;
    private String pedro;
    private String bia;
    private String campanha;
    private String bau;
    private long thorin;
    private long elara;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        bia = novoJogador("Bia");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina\" }");
        campanha = "/api/campanhas/" + ler(criada, "$.id");
        bau = campanha + "/bau";
        thorin = criarPersonagem(pedro, THORIN);
        elara = criarPersonagem(bia, ELARA);
        String codigo = ler(criada, "$.codigoDeConvite");
        postar("/api/convites/" + codigo, pedro, "{ \"personagemId\": " + thorin + " }").andExpect(status().isOk());
        postar("/api/convites/" + codigo, bia, "{ \"personagemId\": " + elara + " }").andExpect(status().isOk());
    }

    @Test
    void oMestrePoeOJogadorPegaETodosVeemNoRegistro() throws Exception {
        buscar(bau, pedro).andExpect(jsonPath("$.itens.length()").value(0)).andExpect(jsonPath("$.moedas.po").value(0));
        postar(bau + "/colocar", mestre, """
                { "descricao": "Covil", "po": 100, "itens": [{ "codigo": "tocha", "quantidade": 5 }, { "codigo": "arma-1:espada-longa" }] }
                """).andExpect(status().isOk()).andExpect(jsonPath("$.itens.length()").value(2));

        postar(bau + "/pegar", pedro, "{ \"po\": 30, \"itens\": [{ \"codigo\": \"tocha\", \"quantidade\": 2 }, { \"codigo\": \"arma-1:espada-longa\" }] }")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens.length()").value(1)).andExpect(jsonPath("$.itens[0].quantidade").value(3))
                .andExpect(jsonPath("$.moedas.po").value(70)).andExpect(jsonPath("$.comigo.bolsa.po").value(30));
        buscar("/api/personagens/" + thorin + "/inventario", pedro)
                .andExpect(jsonPath("$.itens[?(@.codigo == 'arma-1:espada-longa')].nome").value("Espada longa +1"));
        buscar(campanha + "/tesouros", bia).andExpect(jsonPath("$[0].personagem").value("Thorin"))
                .andExpect(jsonPath("$[0].descricao").value("Pegou do baú"))
                .andExpect(jsonPath("$[1].personagem").value("Baú do grupo"));
    }

    @Test
    void naoDaParaPegarMaisDoQueTemNemGuardarOQueNaoETeu() throws Exception {
        postar(bau + "/colocar", mestre, "{ \"po\": 10, \"itens\": [{ \"codigo\": \"tocha\", \"quantidade\": 2 }] }").andExpect(status().isOk());
        postar(bau + "/pegar", pedro, "{ \"po\": 5, \"itens\": [{ \"codigo\": \"tocha\", \"quantidade\": 3 }] }")
                .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.erros[0]").value("Só tem 2 de Tocha no baú"));
        postar(bau + "/pegar", pedro, "{ \"po\": 11 }").andExpect(status().isUnprocessableContent());
        postar(bau + "/pegar", pedro, "{ \"po\": -5 }").andExpect(status().isBadRequest());
        postar(bau + "/pegar", pedro, "{}").andExpect(status().isUnprocessableContent());
        postar(bau + "/guardar", pedro, "{ \"itens\": [{ \"codigo\": \"tocha\" }] }").andExpect(status().isUnprocessableContent());
        postar(bau + "/guardar", pedro, "{ \"po\": 1 }").andExpect(status().isUnprocessableContent());
        buscar(bau, pedro).andExpect(jsonPath("$.moedas.po").value(10)).andExpect(jsonPath("$.itens[0].quantidade").value(2))
                .andExpect(jsonPath("$.comigo.bolsa.po").value(0));
    }

    @Test
    void passarPeloBauNaoRecarregaOItem() throws Exception {
        postar("/api/personagens/" + thorin + "/inventario/itens", pedro, "{ \"codigo\": \"anel-do-ariete\" }").andExpect(status().isOk());
        trocar("/api/personagens/" + thorin + "/inventario/itens/anel-do-ariete/cargas", pedro, "{ \"restantes\": 1 }").andExpect(status().isOk());
        String item = "{ \"itens\": [{ \"codigo\": \"anel-do-ariete\" }] }";
        postar(bau + "/guardar", pedro, item).andExpect(status().isOk());
        postar(bau + "/pegar", bia, item).andExpect(status().isOk());
        buscar("/api/personagens/" + elara + "/inventario", bia)
                .andExpect(jsonPath("$.itens[?(@.codigo == 'anel-do-ariete')].cargas.restantes").value(1));
        assertThat(banco.queryForObject("select count(*) from bau_item", Integer.class)).isZero();
    }

    @Test
    void oMestreDivideAsMoedasEOQueSobraFica() throws Exception {
        postar(bau + "/colocar", mestre, "{ \"po\": 101, \"pp\": 1 }").andExpect(status().isOk());
        postar(bau + "/dividir", pedro, null).andExpect(status().isForbidden());
        postar(bau + "/dividir", mestre, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.moedas.po").value(1)).andExpect(jsonPath("$.moedas.pp").value(1));
        buscar(bau, bia).andExpect(jsonPath("$.comigo.bolsa.po").value(50));
        postar(bau + "/dividir", mestre, null).andExpect(status().isUnprocessableContent());
    }

    @Test
    void soOMestrePoeTiraESorteiaEQuemEDeForaNaoVe() throws Exception {
        String tocha = "{ \"itens\": [{ \"codigo\": \"tocha\" }] }";
        postar(bau + "/colocar", pedro, tocha).andExpect(status().isForbidden());
        postar(bau + "/colocar", mestre, tocha).andExpect(status().isOk());
        postar(bau + "/tirar", pedro, tocha).andExpect(status().isForbidden());
        postar(bau + "/tirar", mestre, tocha).andExpect(status().isOk()).andExpect(jsonPath("$.itens.length()").value(0));
        postar(bau + "/pegar", mestre, tocha).andExpect(status().isUnprocessableContent()); // o mestre não tem personagem
        postar(campanha + "/tesouros/sortear", pedro, "{ \"valorEmPo\": 100 }").andExpect(status().isForbidden());
        buscar(bau, novoJogador("Caio")).andExpect(status().isForbidden());
    }

    @Test
    void oSorteioNaoEntregaNada() throws Exception {
        dados.proximos(1, 1, 1, 1);
        postar(campanha + "/tesouros/sortear", mestre, "{ \"valorEmPo\": 50, \"objetos\": false }").andExpect(status().isOk())
                .andExpect(jsonPath("$.itens.length()").value(0)).andExpect(jsonPath("$.moedas.po").isNumber());
        postar(campanha + "/tesouros/sortear", mestre, "{ \"valorEmPo\": 0 }").andExpect(status().isUnprocessableContent());
        buscar(campanha + "/tesouros", mestre).andExpect(jsonPath("$.length()").value(0));
        buscar(bau, mestre).andExpect(jsonPath("$.moedas.po").value(0)).andExpect(jsonPath("$.comigo").isEmpty());
    }
}
