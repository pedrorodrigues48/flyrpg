package br.com.flyrpg.magia;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

class MagiaApiTest extends ApiTest {

    String pedro;
    String magias;

    @BeforeEach
    void criarElara() throws Exception {
        pedro = novoJogador("Pedro");
        magias = "/api/personagens/" + criarPersonagem(pedro, ELARA) + "/magias";
    }

    void prepararAsMagiasDaElara() throws Exception {
        trocar(magias, pedro, """
                { "truques": ["luz", "raio-de-fogo", "maos-magicas"],
                  "magias": ["misseis-magicos", "detectar-magia", "recuo-acelerado", "sono"] }
                """)
                .andExpect(status().isOk());
    }

    ResultActions conjurar(String magia, int circulo, boolean ritual) throws Exception {
        return postar(magias + "/conjuracoes", pedro, """
                { "magia": "%s", "circulo": %d, "ritual": %b }
                """.formatted(magia, circulo, ritual));
    }

    @Test
    void aMagiaDaMagaNoNivel1() throws Exception {
        // INT 16 (+3) e proficiência +2: CD 8 + 2 + 3 = 13, ataque +5
        buscar(magias, pedro)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.atributo").value("INTELIGENCIA"))
                .andExpect(jsonPath("$.cd").value(13))
                .andExpect(jsonPath("$.bonusDeAtaque").value(5))
                .andExpect(jsonPath("$.prepara").value(true))
                .andExpect(jsonPath("$.limiteDeTruques").value(3))
                .andExpect(jsonPath("$.limiteDeMagias").value(4))
                .andExpect(jsonPath("$.espacos[0].circulo").value(1))
                .andExpect(jsonPath("$.espacos[0].maximo").value(2))
                .andExpect(jsonPath("$.espacos[0].disponiveis").value(2));
    }

    @Test
    void quemNaoConjuraRecebe422() throws Exception {
        long thorin = criarPersonagem(pedro, THORIN);

        buscar("/api/personagens/" + thorin + "/magias", pedro)
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]").value("Guerreiro não conjura magias"));
    }

    @Nested
    class Escolha {

        @Test
        void asMagiasEscolhidasFicamGuardadas() throws Exception {
            prepararAsMagiasDaElara();

            buscar(magias, pedro)
                    .andExpect(jsonPath("$.truques.length()").value(3))
                    .andExpect(jsonPath("$.magias.length()").value(4))
                    .andExpect(jsonPath("$.magias[*].nome", hasItem("Mísseis Mágicos")));
        }

        @Test
        void asRegrasDaEscolhaVoltamTodasJuntas() throws Exception {
            trocar(magias, pedro, """
                    { "truques": ["chama-sagrada"],
                      "magias": ["bola-de-fogo", "misseis-magicos", "sono", "escudo-arcano", "armadura-arcana"] }
                    """)
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.erros", hasItem("Chama Sagrada não está na lista de magias da classe")))
                    .andExpect(jsonPath("$.erros", hasItem("Bola de Fogo é de 3º círculo; no nível 1 o máximo é 1º")))
                    .andExpect(jsonPath("$.erros", hasItem("Escolheu 5 magias; dá pra preparar no máximo 4")));
        }

        @Test
        void trocarAsMagiasNaoDevolveOsEspacosGastos() throws Exception {
            prepararAsMagiasDaElara();
            conjurar("misseis-magicos", 1, false);

            trocar(magias, pedro, """
                    { "truques": ["luz"], "magias": ["misseis-magicos"] }
                    """)
                    .andExpect(jsonPath("$.espacos[0].disponiveis").value(1));
        }
    }

    @Nested
    class Conjuracao {

        @BeforeEach
        void preparar() throws Exception {
            prepararAsMagiasDaElara();
        }

        @Test
        void conjurarGastaUmEspacoDoCirculo() throws Exception {
            conjurar("misseis-magicos", 1, false)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.circuloGasto").value(1))
                    .andExpect(jsonPath("$.magias.espacos[0].disponiveis").value(1));
        }

        @Test
        void quandoOsEspacosAcabamNaoConjura() throws Exception {
            conjurar("misseis-magicos", 1, false);
            conjurar("sono", 1, false);

            conjurar("misseis-magicos", 1, false)
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.erros[0]").value("Os espaços de 1º círculo acabaram"));
        }

        @Test
        void truqueNaoGastaEspaco() throws Exception {
            conjurar("raio-de-fogo", 0, false)
                    .andExpect(jsonPath("$.circuloGasto").value(0))
                    .andExpect(jsonPath("$.magias.espacos[0].disponiveis").value(2));
        }

        @Test
        void ritualNaoGastaEspaco() throws Exception {
            conjurar("detectar-magia", 0, true)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.circuloGasto").value(0))
                    .andExpect(jsonPath("$.magias.espacos[0].disponiveis").value(2));
        }

        @Test
        void soConjuraOQueEstaPreparado() throws Exception {
            conjurar("escudo-arcano", 1, false)
                    .andExpect(status().isUnprocessableContent())
                    .andExpect(jsonPath("$.erros[0]").value("Escudo Arcano não está entre as magias preparadas"));
        }
    }

    @Nested
    class Concentracao {

        @BeforeEach
        void preparar() throws Exception {
            prepararAsMagiasDaElara();
        }

        @Test
        void magiaDeConcentracaoFicaMarcada() throws Exception {
            conjurar("detectar-magia", 0, true);

            buscar(magias, pedro).andExpect(jsonPath("$.concentrandoEm.nome").value("Detectar Magia"));
        }

        @Test
        void outraConcentracaoDerrubaAPrimeira() throws Exception {
            conjurar("detectar-magia", 0, true);

            conjurar("recuo-acelerado", 1, false)
                    .andExpect(jsonPath("$.concentracaoEncerrada.codigo").value("detectar-magia"))
                    .andExpect(jsonPath("$.concentracaoEncerrada.nome").value("Detectar Magia"))
                    .andExpect(jsonPath("$.magias.concentrandoEm.codigo").value("recuo-acelerado"));
        }

        @Test
        void encerrarAConcentracaoNaMao() throws Exception {
            conjurar("detectar-magia", 0, true);

            apagar(magias + "/concentracao", pedro)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.concentrandoEm").doesNotExist());
        }
    }
}
