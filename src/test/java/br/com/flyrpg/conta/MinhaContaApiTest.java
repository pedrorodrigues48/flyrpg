package br.com.flyrpg.conta;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

/** Trocar a senha, o limite de tentativas, baixar os dados e apagar a conta. */
class MinhaContaApiTest extends ApiTest {

    private static final String EU = "/api/contas/eu";
    private static final String CASA = "10.0.0.1";
    private static final String ESTRANHO = "10.0.0.66";
    private static final String MOCKMVC = "127.0.0.1"; // quem chama sem dizer de onde

    private String pedro;

    @BeforeEach
    void temUmaConta() throws Exception {
        pedro = novoJogador("Pedro");
    }

    private ResultActions entrar(String senha, String endereco) throws Exception {
        return api.perform(post("/api/contas/login").contentType(MediaType.APPLICATION_JSON)
                .with(pedido -> {
                    pedido.setRemoteAddr(endereco);
                    return pedido;
                })
                .content("{ \"email\": \"pedro@flyrpg.dev\", \"senha\": \"" + senha + "\" }"));
    }

    private ResultActions trocarSenha(String atual, String nova) throws Exception {
        return trocar(EU + "/senha", pedro, "{ \"atual\": \"" + atual + "\", \"nova\": \"" + nova + "\" }");
    }

    @Nested
    class TrocarASenha {

        @Test
        void derrubaOsOutrosLoginsEQuemTrocouContinuaDentro() throws Exception {
            String celular = ler(entrar(SENHA, CASA), "$.token");
            buscar(EU, celular).andExpect(status().isOk());

            String novo = ler(trocarSenha(SENHA, "dado-de-doze").andExpect(status().isOk()), "$.token");

            buscar(EU, celular).andExpect(status().isUnauthorized());
            buscar(EU, pedro).andExpect(status().isUnauthorized());
            buscar(EU, novo).andExpect(status().isOk());
            entrar(SENHA, CASA).andExpect(status().isUnauthorized());
            entrar("dado-de-doze", CASA).andExpect(status().isOk());
        }

        @Test
        void pedeASenhaAtualENaoDerrubaNinguemSeElaEstiverErrada() throws Exception {
            trocarSenha("chute-qualquer", "dado-de-doze").andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.detail").value("A senha atual não confere"));
            buscar(EU, pedro).andExpect(status().isOk());
        }

        @Test
        void aSenhaNovaSegueAMesmaRegraDoCadastro() throws Exception {
            trocarSenha(SENHA, "curta").andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.campos.nova").value("A senha precisa ter de 8 a 72 caracteres"));
        }

        @Test
        void naoMexeNoLoginDosOutros() throws Exception {
            String bia = novoJogador("Bia");
            trocarSenha(SENHA, "dado-de-doze").andExpect(status().isOk());
            buscar(EU, bia).andExpect(status().isOk());
        }
    }

    @Nested
    class Tentativas {

        @Autowired
        private LimiteDeTentativas limite;

        /** A conta fica na memória da API, que é a mesma para todos os testes. */
        @BeforeEach
        @AfterEach
        void esquecer() {
            limite.zerar("pedro@flyrpg.dev", ESTRANHO);
            limite.zerar("pedro@flyrpg.dev", MOCKMVC);
        }

        @Test
        void depoisDeCincoErrosNemASenhaCertaEntraDaqueleEndereco() throws Exception {
            for (int i = 0; i < 5; i++) {
                entrar("chute-" + i, ESTRANHO).andExpect(status().isUnauthorized());
            }
            entrar(SENHA, ESTRANHO).andExpect(status().isTooManyRequests())
                    .andExpect(jsonPath("$.detail").value(containsString("tentativas demais")));
            // A dona da conta, de outro lugar, entra normalmente
            entrar(SENHA, CASA).andExpect(status().isOk());
        }

        @Test
        void chutarASenhaAtualTambemConta() throws Exception {
            for (int i = 0; i < 5; i++) {
                trocarSenha("chute-" + i, "dado-de-doze").andExpect(status().isForbidden());
            }
            trocarSenha(SENHA, "dado-de-doze").andExpect(status().isTooManyRequests());
            entrar(SENHA, MOCKMVC).andExpect(status().isTooManyRequests());
        }
    }

    @Nested
    class BaixarMeusDados {

        @Test
        void levaOQueEhMeuENadaDosOutrosNemASenha() throws Exception {
            long thorin = criarPersonagem(pedro, THORIN);
            postar("/api/personagens/" + thorin + "/diario", pedro, "{ \"titulo\": \"Dia 1\", \"texto\": \"meu-segredo\" }").andExpect(status().isCreated());
            String bia = novoJogador("Bia");
            long elara = criarPersonagem(bia, ELARA);
            postar("/api/personagens/" + elara + "/diario", bia, "{ \"titulo\": \"Dia 1\", \"texto\": \"segredo-da-bia\" }").andExpect(status().isCreated());
            var campanha = postar("/api/campanhas", pedro, "{ \"nome\": \"A Mina\" }");
            String url = "/api/campanhas/" + ler(campanha, "$.id");
            postar("/api/convites/" + ler(campanha, "$.codigoDeConvite"), bia, "{ \"personagemId\": " + elara + " }").andExpect(status().isOk());
            postar(url + "/chat", bia, "{ \"texto\": \"fala-da-bia\" }").andExpect(status().is2xxSuccessful());
            postar(url + "/chat", pedro, "{ \"texto\": \"fala-do-pedro\" }").andExpect(status().is2xxSuccessful());

            buscar(EU + "/dados", pedro).andExpect(status().isOk())
                    .andExpect(jsonPath("$.conta[0].email").value("pedro@flyrpg.dev"))
                    .andExpect(jsonPath("$.personagens[0].nome").value("Thorin"))
                    .andExpect(jsonPath("$.anotacao[0].texto").value("meu-segredo"))
                    .andExpect(jsonPath("$.campanha[0].nome").value("A Mina"))
                    .andExpect(content().string(containsString("fala-do-pedro")))
                    .andExpect(content().string(not(containsString("bcrypt"))))
                    .andExpect(content().string(not(containsString("senha_hash"))))
                    .andExpect(content().string(not(containsString("bia"))))
                    .andExpect(content().string(not(containsString("Elara"))));
            // Quem joga não leva o que é do mestre
            buscar(EU + "/dados", bia).andExpect(jsonPath("$.campanha").isEmpty())
                    .andExpect(jsonPath("$.membro_campanha[0].campanha").value("A Mina"))
                    .andExpect(content().string(not(containsString("fala-do-pedro"))));
        }

        /** Tabela nova com dono, personagem ou campanha: ou entra no arquivo, ou entra aqui com o motivo. */
        @Test
        void nenhumaTabelaFicaDeForaSemMotivo() throws Exception {
            Set<String> comMotivo = Set.of(
                    "combate", "combatente", "registro_do_combate", // o jogo de todos, com os outros dentro
                    "bau", "bau_item", "tesouro_entregue", // é do grupo
                    "conteudo_na_campanha", // o conteúdo já vai; aqui é o pedido de liberar
                    "mapa", "mapa_ficha", "mapa_imagem"); // posições e imagem: o aviso do arquivo diz
            List<String> comDono = banco.queryForList("""
                    select distinct table_name from information_schema.columns
                     where table_schema = 'public' and column_name in ('usuario_id', 'dono_id', 'personagem_id', 'campanha_id')
                    """, String.class);
            Set<String> noArquivo = ler(buscar(EU + "/dados", pedro), "$.keys()");
            assertThat(comDono).filteredOn(t -> !t.equals("personagem") && !comMotivo.contains(t))
                    .allSatisfy(tabela -> assertThat(noArquivo).contains(tabela));
        }
    }

    @Nested
    class ApagarAConta {

        private ResultActions apagarConta(String token, String senha) throws Exception {
            return postar(EU + "/apagar", token, "{ \"senha\": \"" + senha + "\" }");
        }

        private int linhas(String tabela) {
            return banco.queryForObject("select count(*) from " + tabela, Integer.class);
        }

        @Test
        void pedeASenha() throws Exception {
            apagarConta(pedro, "chute-qualquer").andExpect(status().isForbidden());
            buscar(EU, pedro).andExpect(status().isOk());
        }

        @Test
        void someTudoOQueEhDaPessoaEOTokenDeixaDeValer() throws Exception {
            criarPersonagem(pedro, THORIN);
            postar("/api/campanhas", pedro, "{ \"nome\": \"Só minha\" }").andExpect(status().isCreated());
            postar("/api/conteudos?tipo=ITEM", pedro, "{ \"nome\": \"Pedra\", \"dados\": { \"pesoEmLibras\": 1 } }").andExpect(status().isCreated());
            buscar(EU + "/o-que-some", pedro).andExpect(jsonPath("$.personagens[0]").value("Thorin"))
                    .andExpect(jsonPath("$.mesasSoMinhas[0]").value("Só minha"))
                    .andExpect(jsonPath("$.mesasComOutros").isEmpty());

            apagarConta(pedro, SENHA).andExpect(status().isNoContent());

            buscar(EU, pedro).andExpect(status().isUnauthorized());
            for (String tabela : List.of("usuario", "personagem", "campanha", "membro_campanha", "rolagem")) {
                assertThat(linhas(tabela)).as(tabela).isZero();
            }
            assertThat(banco.queryForObject("select count(*) from conteudo where origem = 'USUARIO'", Integer.class)).isZero();
            novoJogador("Pedro"); // o e-mail fica livre
        }

        @Test
        void quemMestraParaOutrosPrecisaEncerrarAMesaAntes() throws Exception {
            var campanha = postar("/api/campanhas", pedro, "{ \"nome\": \"A Mina\" }");
            String bia = novoJogador("Bia");
            postar("/api/convites/" + ler(campanha, "$.codigoDeConvite"), bia, "{}").andExpect(status().isOk());
            buscar(EU + "/o-que-some", pedro).andExpect(jsonPath("$.mesasComOutros[0].nome").value("A Mina"))
                    .andExpect(jsonPath("$.mesasComOutros[0].jogadores").value(1));

            apagarConta(pedro, SENHA).andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.erros[0]").value(containsString("A Mina")));
            buscar("/api/campanhas/" + ler(campanha, "$.id"), bia).andExpect(status().isOk());

            // Bia só joga: a mesa continua sem ela
            apagarConta(bia, SENHA).andExpect(status().isNoContent());
            buscar("/api/campanhas/" + ler(campanha, "$.id"), pedro).andExpect(jsonPath("$.membros.length()").value(1));
            apagarConta(pedro, SENHA).andExpect(status().isNoContent());
        }

        @Test
        void aFichaDeQuemUsaOConteudoDelaContinuaIgual() throws Exception {
            String bia = novoJogador("Bia");
            var campanha = postar("/api/campanhas", bia, "{ \"nome\": \"A Mina\" }");
            String url = "/api/campanhas/" + ler(campanha, "$.id");
            postar("/api/convites/" + ler(campanha, "$.codigoDeConvite"), pedro, "{}").andExpect(status().isOk());
            var criada = postar("/api/conteudos?tipo=ITEM", pedro, """
                    { "nome": "Espada do Tio", "dados": { "pesoEmLibras": 3,
                      "arma": { "categoria": "MARCIAL", "aDistancia": false, "dano": "1d8", "tipoDeDano": "CORTANTE",
                                "propriedades": [] } } }
                    """).andExpect(status().isCreated());
            postar("/api/conteudos?tipo=ITEM", pedro, "{ \"nome\": \"Ninguém usa\", \"dados\": { \"pesoEmLibras\": 1 } }").andExpect(status().isCreated());
            String codigo = ler(criada, "$.codigo");
            long id = ((Number) ler(criada, "$.id")).longValue();
            trocar("/api/conteudos/" + id + "/campanhas/" + ler(campanha, "$.id"), pedro, null).andExpect(status().isOk());
            trocar(url + "/conteudos/" + id, bia, null).andExpect(status().isOk());
            long elara = criarPersonagem(bia, ELARA);
            String inventario = "/api/personagens/" + elara + "/inventario";
            postar(inventario + "/itens", bia, "{ \"codigo\": \"" + codigo + "\" }").andExpect(status().isOk());
            String antes = buscar(inventario, bia).andReturn().getResponse().getContentAsString();
            String ataquesAntes = buscar("/api/personagens/" + elara + "/ataques", bia).andReturn().getResponse().getContentAsString();

            apagarConta(pedro, SENHA).andExpect(status().isNoContent());

            buscar(inventario, bia).andExpect(status().isOk()).andExpect(content().json(antes));
            buscar("/api/personagens/" + elara + "/ataques", bia).andExpect(content().json(ataquesAntes));
            assertThat(banco.queryForList("select nome from conteudo where origem = 'USUARIO'", String.class)).containsExactly("Espada do Tio");
            assertThat(banco.queryForObject("select count(*) from conteudo where dono_id is not null", Integer.class)).isZero();
            buscar(url + "/conteudos", bia).andExpect(status().isOk()).andExpect(jsonPath("$").isEmpty());
        }
    }
}
