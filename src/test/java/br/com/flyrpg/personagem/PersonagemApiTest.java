package br.com.flyrpg.personagem;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import br.com.flyrpg.criacao.CriacaoController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class PersonagemApiTest extends ApiTest {

    String pedro;

    @BeforeEach
    void entrar() throws Exception {
        pedro = novoJogador("Pedro");
    }

    @Nested
    class Criacao {

        @Test
        void criarDevolveOPersonagemComOsBonusDaRacaJaSomados() throws Exception {
            postar("/api/personagens", pedro, THORIN)
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.nome").value("Thorin"))
                    .andExpect(jsonPath("$.sistema").value("DND_5E"))
                    .andExpect(jsonPath("$.raca.nome").value("Anão da Colina"))
                    .andExpect(jsonPath("$.classe.codigo").value("guerreiro"))
                    .andExpect(jsonPath("$.nivel").value(1))
                    .andExpect(jsonPath("$.atributos.constituicao").value(16))
                    .andExpect(jsonPath("$.atributos.sabedoria").value(14))
                    .andExpect(jsonPath("$.pericias", containsInAnyOrder(
                            "ATLETISMO", "PERCEPCAO", "INTUICAO", "RELIGIAO")))
                    .andExpect(jsonPath("$.pvAtual").value(14));
        }

        @Test
        void regrasQuebradasDevolvem422ComTodosOsErrosDeUmaVez() throws Exception {
            postar("/api/personagens", pedro, """
                    { "nome": "Errado", "raca": "orc-das-montanhas", "classe": "guerreiro", "antecedente": "acolito",
                      "metodo": "VALORES_PADRAO",
                      "atributos": { "forca": 15, "destreza": 10, "constituicao": 14,
                                     "inteligencia": 8, "sabedoria": 13, "carisma": 12 },
                      "periciasDaClasse": ["ATLETISMO"] }
                    """)
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.title").value("Regra do jogo"))
                    .andExpect(jsonPath("$.erros", hasItem("Raça não existe: orc-das-montanhas")))
                    .andExpect(jsonPath("$.erros", hasItem("Guerreiro escolhe 2 perícias, vieram 1")));
        }

        @Test
        void oExemploDoSwaggerCriaUmPersonagemDeVerdade() throws Exception {
            postar("/api/personagens", pedro, CriacaoController.EXEMPLO_THORIN)
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.nome").value("Thorin"));
        }

        @Test
        void periciaQueNaoExisteDevolve400() throws Exception {
            postar("/api/personagens", pedro, THORIN.replace("ATLETISMO", "VOAR"))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    class MetodoDeRolagem {

        /** 6 valores: 15, 14, 13, 12, 10 e 8 (o menor de cada 4d6 é descartado). */
        void viciarOsDados() {
            dados.proximos(5, 5, 5, 1, 5, 5, 4, 1, 5, 4, 4, 1, 4, 4, 4, 1, 4, 3, 3, 1, 3, 3, 2, 1);
        }

        String thorinRolado(long rolagemId) {
            return THORIN.replace("\"VALORES_PADRAO\"", "\"ROLAGEM\", \"rolagemDeAtributosId\": " + rolagemId);
        }

        @Test
        void oServidorRolaOs4d6EDescartaOMenor() throws Exception {
            viciarOsDados();

            postar("/api/personagens/rolagens-de-atributos", pedro, null)
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.valores", containsInAnyOrder(15, 14, 13, 12, 10, 8)))
                    .andExpect(jsonPath("$.detalhes[0].dados", containsInAnyOrder(5, 5, 5, 1)))
                    .andExpect(jsonPath("$.detalhes[0].descartado").value(1));
        }

        @Test
        void criarComARolagemDoServidor() throws Exception {
            viciarOsDados();
            Integer rolagem = ler(postar("/api/personagens/rolagens-de-atributos", pedro, null), "$.id");

            postar("/api/personagens", pedro, thorinRolado(rolagem))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.atributos.forca").value(15));
        }

        @Test
        void aMesmaRolagemNaoServePraDoisPersonagens() throws Exception {
            viciarOsDados();
            Integer rolagem = ler(postar("/api/personagens/rolagens-de-atributos", pedro, null), "$.id");
            postar("/api/personagens", pedro, thorinRolado(rolagem)).andExpect(status().isCreated());

            postar("/api/personagens", pedro, thorinRolado(rolagem))
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.erros[0]").value("Essa rolagem de atributos já foi usada em outro personagem"));
        }

        @Test
        void valoresQueNaoSaoOsDaRolagemSaoRecusados() throws Exception {
            dados.proximos(6, 6, 6, 6, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1);
            Integer rolagem = ler(postar("/api/personagens/rolagens-de-atributos", pedro, null), "$.id");

            postar("/api/personagens", pedro, thorinRolado(rolagem))
                    .andExpect(status().isUnprocessableContent());
        }

        @Test
        void semARolagemDoServidorNaoDaPraUsarOMetodo() throws Exception {
            postar("/api/personagens", pedro, THORIN.replace("\"VALORES_PADRAO\"", "\"ROLAGEM\""))
                    .andExpect(status().isUnprocessableContent());
        }

        @Test
        void aRolagemDeOutroJogadorNaoServe() throws Exception {
            String ana = novoJogador("Ana");
            Integer daAna = ler(postar("/api/personagens/rolagens-de-atributos", ana, null), "$.id");

            postar("/api/personagens", pedro, thorinRolado(daAna)).andExpect(status().isNotFound());
        }
    }

    @Nested
    class Ficha {

        @Test
        void aFichaVemCalculadaPelasRegras() throws Exception {
            long thorin = criarPersonagem(pedro, THORIN);

            buscar("/api/personagens/" + thorin + "/ficha", pedro)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.personagem.nome").value("Thorin"))
                    .andExpect(jsonPath("$.ficha.bonusDeProficiencia").value(2))
                    .andExpect(jsonPath("$.ficha.atributos.CONSTITUICAO.modificador").value(3))
                    .andExpect(jsonPath("$.ficha.pericias.ATLETISMO.valor").value(4))
                    .andExpect(jsonPath("$.ficha.salvaguardas.CONSTITUICAO.valor").value(5))
                    .andExpect(jsonPath("$.ficha.percepcaoPassiva").value(14))
                    .andExpect(jsonPath("$.ficha.classeDeArmadura").value(10))
                    .andExpect(jsonPath("$.ficha.pvMaximo").value(14))
                    .andExpect(jsonPath("$.ficha.deslocamento").value(25));
        }

        @Test
        void aFichaContaOQueOProximoNivelTraz() throws Exception {
            long thorin = criarPersonagem(pedro, THORIN);

            buscar("/api/personagens/" + thorin + "/ficha", pedro)
                    .andExpect(jsonPath("$.proximoNivel.nivel").value(2))
                    .andExpect(jsonPath("$.proximoNivel.daAumentoDeAtributo").value(false))
                    .andExpect(jsonPath("$.proximoNivel.ganhos", hasItem("Surto de Ação (1 uso)")));
        }

        @Test
        void aFichaAvisaQuandoOProximoNivelPedeAumentoDeAtributo() throws Exception {
            long thorin = criarPersonagem(pedro, THORIN);
            for (int i = 0; i < 2; i++) {
                postar("/api/personagens/" + thorin + "/subir-de-nivel", pedro, "{ \"metodoDePv\": \"MEDIA\" }")
                        .andExpect(status().isOk());
            }

            buscar("/api/personagens/" + thorin + "/ficha", pedro)
                    .andExpect(jsonPath("$.personagem.nivel").value(3))
                    .andExpect(jsonPath("$.proximoNivel.nivel").value(4))
                    .andExpect(jsonPath("$.proximoNivel.daAumentoDeAtributo").value(true))
                    .andExpect(jsonPath("$.proximoNivel.ganhos", hasItem("Aumento de Valor de Atributo")));
        }
    }

    @Nested
    class DonoDoPersonagem {

        @Test
        void aListaTemSoOsMeusEmOrdemDeNome() throws Exception {
            criarPersonagem(pedro, THORIN);
            criarPersonagem(pedro, ELARA);
            criarPersonagem(novoJogador("Ana"), THORIN);

            buscar("/api/personagens", pedro)
                    .andExpect(jsonPath("$.length()").value(2))
                    .andExpect(jsonPath("$[0].nome").value("Elara"))
                    .andExpect(jsonPath("$[1].nome").value("Thorin"));
        }

        @Test
        void personagemDeOutroJogadorDevolve403() throws Exception {
            long thorin = criarPersonagem(pedro, THORIN);
            String ana = novoJogador("Ana");

            buscar("/api/personagens/" + thorin + "/ficha", ana)
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.detail").value("Esse personagem não é seu"));
            apagar("/api/personagens/" + thorin, ana).andExpect(status().isForbidden());
        }

        @Test
        void personagemQueNaoExisteDevolve404() throws Exception {
            buscar("/api/personagens/999", pedro).andExpect(status().isNotFound());
        }

        @Test
        void apagarTiraOPersonagem() throws Exception {
            long thorin = criarPersonagem(pedro, THORIN);

            apagar("/api/personagens/" + thorin, pedro).andExpect(status().isNoContent());

            buscar("/api/personagens/" + thorin, pedro).andExpect(status().isNotFound());
        }
    }
}
