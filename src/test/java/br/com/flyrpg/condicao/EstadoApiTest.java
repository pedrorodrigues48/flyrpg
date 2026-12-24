package br.com.flyrpg.condicao;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

class EstadoApiTest extends ApiTest {

    String pedro;
    long thorin;

    @BeforeEach
    void criarThorin() throws Exception {
        pedro = novoJogador("Pedro");
        thorin = criarPersonagem(pedro, THORIN); // 14 PV, d10, CON +3
    }

    String de(long personagem, String caminho) {
        return "/api/personagens/" + personagem + caminho;
    }

    ResultActions dano(long personagem, int valor) throws Exception {
        return postar(de(personagem, "/estado/dano"), pedro, """
                { "valor": %d }
                """.formatted(valor));
    }

    ResultActions cura(int valor) throws Exception {
        return postar(de(thorin, "/estado/cura"), pedro, """
                { "valor": %d }
                """.formatted(valor));
    }

    @Test
    void oEstadoComecaComPvCheioESemCondicoes() throws Exception {
        buscar(de(thorin, "/estado"), pedro)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pv.atual").value(14))
                .andExpect(jsonPath("$.pv.maximo").value(14))
                .andExpect(jsonPath("$.dadosDeVida[0].faces").value(10))
                .andExpect(jsonPath("$.dadosDeVida[0].disponiveis").value(1))
                .andExpect(jsonPath("$.condicoes.length()").value(0))
                .andExpect(jsonPath("$.deslocamento").value(25))
                .andExpect(jsonPath("$.modos.ataques").value("NORMAL"));
    }

    @Nested
    class PontosDeVida {

        @Test
        void osPvTemporariosAbsorvemODanoPrimeiro() throws Exception {
            postar(de(thorin, "/estado/pv-temporarios"), pedro, """
                    { "valor": 5 }
                    """);

            dano(thorin, 8)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.estado.pv.temporarios").value(0))
                    .andExpect(jsonPath("$.estado.pv.atual").value(11));
        }

        @Test
        void perderTemporariosTiraSoDeles() throws Exception {
            postar(de(thorin, "/estado/pv-temporarios"), pedro, """
                    { "valor": 6 }
                    """);

            postar(de(thorin, "/estado/pv-temporarios/perder"), pedro, """
                    { "valor": 4 }
                    """)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.pv.temporarios").value(2))
                    .andExpect(jsonPath("$.pv.atual").value(14));
        }

        @Test
        void chegarA0PvDeixaInconscienteECaido() throws Exception {
            dano(thorin, 14)
                    .andExpect(jsonPath("$.estado.pv.atual").value(0))
                    .andExpect(jsonPath("$.estado.pv.caido").value(true))
                    .andExpect(jsonPath("$.estado.incapacitado").value(true))
                    .andExpect(jsonPath("$.estado.condicoes[*].codigo", containsInAnyOrder("CAIDO", "INCONSCIENTE")));
        }

        @Test
        void danoMassivoMataNaHora() throws Exception {
            // Sobra de dano (28 - 14 = 14) igual ou maior que o PV máximo
            dano(thorin, 28).andExpect(jsonPath("$.estado.pv.morto").value(true));
        }

        @Test
        void curarDo0AcordaMasContinuaCaido() throws Exception {
            dano(thorin, 14);

            cura(5)
                    .andExpect(jsonPath("$.pv.atual").value(5))
                    .andExpect(jsonPath("$.condicoes[*].codigo", containsInAnyOrder("CAIDO")));
        }

        @Test
        void aCuraNaoPassaDoMaximo() throws Exception {
            dano(thorin, 3);

            cura(50).andExpect(jsonPath("$.pv.atual").value(14));
        }

        @Test
        void danoNegativoDevolve400() throws Exception {
            dano(thorin, -3).andExpect(status().isBadRequest());
        }
    }

    @Nested
    class TestesContraAMorte {

        @Test
        void oServidorRolaEUm20NaturalVoltaCom1Pv() throws Exception {
            dano(thorin, 14);
            dados.proximos(20);

            postar(de(thorin, "/estado/testes-contra-morte"), pedro, null)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.rolagem.total").value(20))
                    .andExpect(jsonPath("$.estado.pv.atual").value(1))
                    .andExpect(jsonPath("$.estado.condicoes[*].codigo", containsInAnyOrder("CAIDO")));

            buscar("/api/rolagens", pedro).andExpect(jsonPath("$[0].descricao").value("Teste contra a morte"));
        }

        @Test
        void tresFalhasMatam() throws Exception {
            dano(thorin, 14);
            dados.proximos(5, 5, 5);

            for (int i = 0; i < 3; i++) {
                postar(de(thorin, "/estado/testes-contra-morte"), pedro, null);
            }

            buscar(de(thorin, "/estado"), pedro)
                    .andExpect(jsonPath("$.pv.falhasContraMorte").value(3))
                    .andExpect(jsonPath("$.pv.morto").value(true));
        }

        @Test
        void quemEstaDePeNaoRolaNemGastaRolagem() throws Exception {
            postar(de(thorin, "/estado/testes-contra-morte"), pedro, null)
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.erros[0]").value("Só faz teste contra a morte quem está caído a 0 PV"));

            buscar("/api/rolagens", pedro).andExpect(jsonPath("$.length()").value(0));
        }

        @Test
        void estabilizarParaOsTestes() throws Exception {
            dano(thorin, 14);

            postar(de(thorin, "/estado/estabilizar"), pedro, null)
                    .andExpect(jsonPath("$.pv.estavel").value(true));
        }
    }

    @Nested
    class Condicoes {

        @Test
        void envenenadoAtacaComDesvantagem() throws Exception {
            postar(de(thorin, "/estado/condicoes"), pedro, """
                    { "condicao": "ENVENENADO" }
                    """)
                    .andExpect(jsonPath("$.condicoes[0].nome").value("Envenenado"))
                    .andExpect(jsonPath("$.modos.ataques").value("DESVANTAGEM"));

            apagar(de(thorin, "/estado/condicoes/ENVENENADO"), pedro)
                    .andExpect(jsonPath("$.condicoes.length()").value(0))
                    .andExpect(jsonPath("$.modos.ataques").value("NORMAL"));
        }

        @Test
        void exaustao2CortaODeslocamentoPelaMetade() throws Exception {
            trocar(de(thorin, "/estado/exaustao"), pedro, """
                    { "nivel": 2 }
                    """)
                    .andExpect(jsonPath("$.exaustao").value(2))
                    .andExpect(jsonPath("$.deslocamento").value(12));
        }

        @Test
        void exaustao4CortaOPvMaximoEOAtualAcompanha() throws Exception {
            trocar(de(thorin, "/estado/exaustao"), pedro, """
                    { "nivel": 4 }
                    """)
                    .andExpect(jsonPath("$.pv.maximo").value(7))
                    .andExpect(jsonPath("$.pv.atual").value(7));
        }

        @Test
        void exaustao6EhMorte() throws Exception {
            trocar(de(thorin, "/estado/exaustao"), pedro, """
                    { "nivel": 6 }
                    """)
                    .andExpect(jsonPath("$.pv.morto").value(true));
        }

        @Test
        void exaustao7NaoExiste() throws Exception {
            trocar(de(thorin, "/estado/exaustao"), pedro, """
                    { "nivel": 7 }
                    """)
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    class Concentracao {

        long elara; // 7 PV, salvaguarda de CON +1

        @BeforeEach
        void elaraConcentrada() throws Exception {
            elara = criarPersonagem(pedro, ELARA);
            trocar(de(elara, "/magias"), pedro, """
                    { "truques": ["luz"], "magias": ["detectar-magia", "misseis-magicos"] }
                    """).andExpect(status().isOk());
            postar(de(elara, "/magias/conjuracoes"), pedro, """
                    { "magia": "detectar-magia", "ritual": true }
                    """).andExpect(status().isOk());
        }

        @Test
        void passarNaSalvaguardaMantemAMagia() throws Exception {
            dados.proximos(15);

            dano(elara, 3)
                    .andExpect(jsonPath("$.salvaguardaDeConcentracao.expressao").value("1d20+1"))
                    .andExpect(jsonPath("$.salvaguardaDeConcentracao.total").value(16))
                    .andExpect(jsonPath("$.concentracaoEncerrada").doesNotExist());

            buscar(de(elara, "/magias"), pedro).andExpect(jsonPath("$.concentrandoEm.codigo").value("detectar-magia"));
        }

        @Test
        void falharNaSalvaguardaDerrubaAMagia() throws Exception {
            dados.proximos(2);

            dano(elara, 3)
                    .andExpect(jsonPath("$.salvaguardaDeConcentracao.total").value(3))
                    .andExpect(jsonPath("$.concentracaoEncerrada.codigo").value("detectar-magia"))
                    .andExpect(jsonPath("$.concentracaoEncerrada.nome").value("Detectar Magia"));

            buscar(de(elara, "/magias"), pedro).andExpect(jsonPath("$.concentrandoEm").doesNotExist());
        }

        @Test
        void cairInconscienteDerrubaSemRolar() throws Exception {
            dano(elara, 7)
                    .andExpect(jsonPath("$.salvaguardaDeConcentracao").doesNotExist())
                    .andExpect(jsonPath("$.concentracaoEncerrada.codigo").value("detectar-magia"))
                    .andExpect(jsonPath("$.concentracaoEncerrada.nome").value("Detectar Magia"));
        }
    }

    @Nested
    class Descansos {

        @Test
        void oDescansoCurtoGastaDadosDeVida() throws Exception {
            dano(thorin, 10);
            dados.proximos(6);

            postar(de(thorin, "/descansos/curto"), pedro, """
                    { "dados": 1 }
                    """)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.rolagens[0]").value(9))
                    .andExpect(jsonPath("$.pvRecuperados").value(9))
                    .andExpect(jsonPath("$.estado.pv.atual").value(13))
                    .andExpect(jsonPath("$.estado.dadosDeVida[0].disponiveis").value(0));

            postar(de(thorin, "/descansos/curto"), pedro, """
                    { "dados": 1 }
                    """)
                    .andExpect(status().isUnprocessableContent());
        }

        @Test
        void oDescansoLongoRecuperaTudoETiraUmaExaustao() throws Exception {
            dano(thorin, 10);
            postar(de(thorin, "/descansos/curto"), pedro, """
                    { "dados": 1 }
                    """);
            trocar(de(thorin, "/estado/exaustao"), pedro, """
                    { "nivel": 1 }
                    """);

            postar(de(thorin, "/descansos/longo"), pedro, null)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.pv.atual").value(14))
                    .andExpect(jsonPath("$.dadosDeVida[0].disponiveis").value(1))
                    .andExpect(jsonPath("$.exaustao").value(0));
        }

        @Test
        void oDescansoLongoDevolveOsEspacosDeMagia() throws Exception {
            long elara = criarPersonagem(pedro, ELARA);
            trocar(de(elara, "/magias"), pedro, """
                    { "magias": ["misseis-magicos"] }
                    """);
            postar(de(elara, "/magias/conjuracoes"), pedro, """
                    { "magia": "misseis-magicos", "circulo": 1 }
                    """);

            postar(de(elara, "/descansos/longo"), pedro, null).andExpect(status().isOk());

            buscar(de(elara, "/magias"), pedro).andExpect(jsonPath("$.espacos[0].disponiveis").value(2));
        }

        @Test
        void a0PvNaoAproveitaODescansoLongo() throws Exception {
            dano(thorin, 14);

            postar(de(thorin, "/descansos/longo"), pedro, null)
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.erros[0]").value("Precisa ter pelo menos 1 PV pra aproveitar o descanso longo"));
        }
    }

    @Test
    void oEstadoDosOutrosEhProibido() throws Exception {
        dano(thorin, 1);

        postar(de(thorin, "/estado/dano"), novoJogador("Ana"), """
                { "valor": 5 }
                """)
                .andExpect(status().isForbidden());
    }
}
