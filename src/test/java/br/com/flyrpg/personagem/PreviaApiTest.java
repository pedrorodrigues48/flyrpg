package br.com.flyrpg.personagem;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** A ficha tomando forma na criação: os números têm de ser os mesmos da ficha criada depois. */
class PreviaApiTest extends ApiTest {

    private static final String PREVIA = "/api/personagens/previa?";
    private static final String ATRIBUTOS = "&forca=15&destreza=10&constituicao=14&inteligencia=8&sabedoria=13&carisma=12";
    private static final String CORPO = """
            { "nome": "Borin", "raca": "%s", "classe": "%s", "antecedente": "acolito", "metodo": "VALORES_PADRAO",
              "atributos": { "forca": 15, "destreza": 10, "constituicao": 14, "inteligencia": 8, "sabedoria": 13, "carisma": 12 },
              "periciasDaClasse": [%s] }
            """;
    private static final String POVO_DO_SAL = """
            { "nome": "Povo do Sal", "efeitos": [{ "tipo": "CA", "valor": 1 }, { "tipo": "PV_POR_NIVEL", "valor": 2 }],
              "dados": { "tamanho": "PEQUENO", "deslocamento": 35, "bonusDeAtributo": { "FORCA": 2, "SABEDORIA": -1 },
                         "atributosAEscolher": 0, "pericias": ["NATUREZA"], "periciasAEscolher": 0, "pvExtraPorNivel": 1,
                         "semPenalidadeDeArmaduraPesada": false, "criticoExtra": false, "descricao": "", "ativavel": false,
                         "saberes": { "idiomas": [], "idiomasAEscolher": 0, "ferramentas": [], "ferramentasAEscolher": 0 } } }
            """;

    private String ana;

    @BeforeEach
    void conta() throws Exception {
        ana = novoJogador("Ana");
    }

    private void mesmaFicha(String raca, String classe, String pericia, String outra) throws Exception {
        ResultActions previa = buscar(PREVIA + "raca=" + raca + "&classe=" + classe + "&antecedente=acolito" + ATRIBUTOS
                + "&pericias=" + pericia + "," + outra, ana).andExpect(status().isOk());
        long id = criarPersonagem(ana, CORPO.formatted(raca, classe, "\"" + pericia + "\", \"" + outra + "\""));
        ResultActions ficha = buscar("/api/personagens/" + id + "/ficha", ana);
        for (String numero : new String[] {"pvMaximo", "classeDeArmadura", "iniciativa", "percepcaoPassiva", "bonusDeProficiencia"}) {
            assertThat((Integer) ler(previa, "$.numeros." + numero)).as(classe + " " + numero)
                    .isEqualTo((Integer) ler(ficha, "$.ficha." + numero));
        }
        assertThat((Object) ler(previa, "$.atributos")).isEqualTo(ler(ficha, "$.ficha.atributos"));
        assertThat((Integer) ler(previa, "$.deslocamento")).isEqualTo((Integer) ler(ficha, "$.ficha.deslocamento"));
        for (String codigo : new String[] {pericia, outra, "RELIGIAO", "INTUICAO"}) {
            previa.andExpect(jsonPath("$.pericias[?(@.pericia == '" + codigo + "')].valor")
                    .value((Integer) ler(ficha, "$.ficha.pericias." + codigo + ".valor")));
        }
    }

    @Test
    void osNumerosSaoOsMesmosDaFichaCriada() throws Exception {
        mesmaFicha("anao-da-colina", "guerreiro", "ATLETISMO", "PERCEPCAO");
        // Defesa sem Armadura: a CA vem de outra conta
        mesmaFicha("humano", "barbaro", "ATLETISMO", "PERCEPCAO");
        mesmaFicha("humano", "monge", "ACROBACIA", "FURTIVIDADE");
    }

    @Test
    void osEfeitosDeUmaRacaCriadaPorAlguemContam() throws Exception {
        postar("/api/conteudos?tipo=RACA", ana, POVO_DO_SAL).andExpect(status().isCreated());
        mesmaFicha("proprio-povo-do-sal", "guerreiro", "ATLETISMO", "PERCEPCAO");
    }

    @Test
    void semNadaEscolhidoVemVaziaEVaiSeCompletando() throws Exception {
        buscar(PREVIA, ana).andExpect(status().isOk())
                .andExpect(jsonPath("$.numeros").doesNotExist())
                .andExpect(jsonPath("$.deslocamento").doesNotExist())
                .andExpect(jsonPath("$.pericias.length()").value(0));

        buscar(PREVIA + "raca=anao-da-colina", ana)
                .andExpect(jsonPath("$.bonusDaRaca.CONSTITUICAO").value(2))
                .andExpect(jsonPath("$.deslocamento").value(25))
                .andExpect(jsonPath("$.ganhos.length()").value(0));

        buscar(PREVIA + "raca=anao-da-colina&classe=guerreiro&antecedente=acolito&sabedoria=13", ana)
                .andExpect(jsonPath("$.salvaguardas").value(containsInAnyOrder("FORCA", "CONSTITUICAO")))
                .andExpect(jsonPath("$.ganhos[0]").value("Estilo de Luta"))
                .andExpect(jsonPath("$.atributos.SABEDORIA.valor").value(14))
                .andExpect(jsonPath("$.atributos.FORCA").doesNotExist())
                // Religião é de INT, que ainda não tem valor
                .andExpect(jsonPath("$.pericias[?(@.pericia == 'INTUICAO')].valor").value(4))
                .andExpect(jsonPath("$.pericias[?(@.pericia == 'RELIGIAO')].valor").value((Object) null))
                .andExpect(jsonPath("$.numeros").doesNotExist());
    }

    @Test
    void oMaisUmAEscolhaSoValeNoQueARacaDeixa() throws Exception {
        buscar(PREVIA + "raca=meio-elfo&atributosDaRaca=FORCA,CARISMA", ana)
                .andExpect(jsonPath("$.bonusDaRaca.CARISMA").value(2))
                .andExpect(jsonPath("$.bonusDaRaca.FORCA").value(1));
    }

    @Test
    void naoMostraARacaDeOutraPessoaNemAceitaValorAbsurdo() throws Exception {
        postar("/api/conteudos?tipo=RACA", novoJogador("Bia"), POVO_DO_SAL).andExpect(status().isCreated());
        buscar(PREVIA + "raca=proprio-povo-do-sal", ana).andExpect(status().isNotFound());
        buscar(PREVIA + "forca=99", ana).andExpect(status().isUnprocessableEntity());
        buscar("/api/personagens", ana).andExpect(jsonPath("$.length()").value(0));
    }
}
