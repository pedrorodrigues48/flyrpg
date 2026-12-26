package br.com.flyrpg.personagem;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Raça e antecedente criados por alguém: da criação do personagem à ficha. */
class OrigemPropriaApiTest extends ApiTest {

    private static final String RACAS = "/api/conteudos?tipo=RACA";
    private static final String ANTECEDENTES = "/api/conteudos?tipo=ANTECEDENTE";
    private static final String POVO_DO_SAL = """
            { "nome": "Povo do Sal", "fonte": "Caderno da mesa, p. 9",
              "efeitos": [{ "tipo": "CA", "valor": 1 }, { "tipo": "PV_POR_NIVEL", "valor": 2 }],
              "dados": { "tamanho": "PEQUENO", "deslocamento": 35, "bonusDeAtributo": { "FORCA": 2, "SABEDORIA": -1 },
                         "atributosAEscolher": 1, "atributosProibidosNaEscolha": ["FORCA"], "pericias": ["NATUREZA"],
                         "periciasAEscolher": 1, "pvExtraPorNivel": 1, "semPenalidadeDeArmaduraPesada": false,
                         "saberes": { "idiomas": ["comum"], "idiomasAEscolher": 1, "ferramentas": ["lira"], "ferramentasAEscolher": 0 },
                         "criticoExtra": false, "descricao": "Pele que brilha com a maré.",
                         "usos": { "base": 1, "descanso": "LONGO", "vezesONivel": 0 }, "ativavel": false } }
            """;
    private static final String FAROLEIRA = """
            { "nome": "Faroleira", "efeitos": [{ "tipo": "INICIATIVA", "valor": 2 }],
              "dados": { "pericias": ["SOBREVIVENCIA", "INVESTIGACAO"], "saberes": { "idiomas": [], "idiomasAEscolher": 0,
                         "ferramentas": ["ferramentas-de-navegacao"], "ferramentasAEscolher": 0 },
                         "descricao": "Você sempre acha abrigo na costa.", "ativavel": false } }
            """;
    private static final String MARINA = """
            { "nome": "Marina", "raca": "proprio-povo-do-sal", "classe": "guerreiro", "antecedente": "proprio-faroleira",
              "metodo": "VALORES_PADRAO",
              "atributos": { "forca": 15, "destreza": 10, "constituicao": 14, "inteligencia": 8, "sabedoria": 13, "carisma": 12 },
              "periciasDaClasse": ["ATLETISMO", "PERCEPCAO"], "periciasDaRaca": ["FURTIVIDADE"], "atributosDaRaca": ["CONSTITUICAO"] }
            """;

    private String pedro;

    @BeforeEach
    void conta() throws Exception {
        pedro = novoJogador("Pedro");
    }

    private static long id(ResultActions resposta) throws Exception {
        return ((Integer) ler(resposta, "$.id")).longValue();
    }

    private long criarPovo(String token) throws Exception {
        return id(postar(RACAS, token, POVO_DO_SAL).andExpect(status().isCreated()));
    }

    private long criarFaroleira(String token) throws Exception {
        return id(postar(ANTECEDENTES, token, FAROLEIRA).andExpect(status().isCreated()));
    }

    private ResultActions fichaDaMarina(long marina) throws Exception {
        // PV: d10 cheio + CON 15 (+2) + 1 da raça + 2 do efeito
        return buscar("/api/personagens/" + marina + "/ficha", pedro).andExpect(status().isOk())
                .andExpect(jsonPath("$.personagem.raca.nome").value("Povo do Sal"))
                .andExpect(jsonPath("$.personagem.antecedente.nome").value("Faroleira"))
                .andExpect(jsonPath("$.ficha.atributos.FORCA.valor").value(17))
                .andExpect(jsonPath("$.ficha.atributos.SABEDORIA.valor").value(12))
                .andExpect(jsonPath("$.ficha.pvMaximo").value(15))
                .andExpect(jsonPath("$.ficha.classeDeArmadura").value(11))
                .andExpect(jsonPath("$.ficha.iniciativa").value(2))
                .andExpect(jsonPath("$.ficha.deslocamento").value(35))
                .andExpect(jsonPath("$.ficha.pericias.NATUREZA.proficiente").value(true))
                .andExpect(jsonPath("$.ficha.pericias.SOBREVIVENCIA.proficiente").value(true));
    }

    // ---------- Na criação e na ficha ----------

    @Test
    void osNumerosDaRacaEDoAntecedenteEntramNaFicha() throws Exception {
        criarPovo(pedro);
        criarFaroleira(pedro);

        long marina = criarPersonagem(pedro, MARINA);

        fichaDaMarina(marina).andExpect(jsonPath("$.personagem.pvAtual").value(15));
        buscar("/api/personagens/" + marina + "/saberes", pedro)
                .andExpect(jsonPath("$.idiomas[0].de").value("Povo do Sal"))
                .andExpect(jsonPath("$.idiomasFaltando").value(1))
                .andExpect(jsonPath("$.ferramentas[*].codigo", hasItems("lira", "ferramentas-de-navegacao")));
        buscar("/api/personagens", pedro).andExpect(jsonPath("$[0].raca.nome").value("Povo do Sal"));
    }

    @Test
    void oTextoEOsUsosFicamNasCaracteristicas() throws Exception {
        criarPovo(pedro);
        criarFaroleira(pedro);
        String caracteristicas = "/api/personagens/" + criarPersonagem(pedro, MARINA) + "/caracteristicas";

        buscar(caracteristicas, pedro).andExpect(jsonPath("$.daOrigem", hasSize(2)))
                .andExpect(jsonPath("$.daOrigem[0].descricao").value("Pele que brilha com a maré."))
                .andExpect(jsonPath("$.daOrigem[0].contadores[0].restantes").value(1))
                .andExpect(jsonPath("$.daOrigem[1].nome").value("Faroleira"));

        postar(caracteristicas + "/usar", pedro, "{ \"chave\": \"raca/proprio-povo-do-sal\", \"quantidade\": 1 }")
                .andExpect(status().isOk()).andExpect(jsonPath("$.daOrigem[0].contadores[0].restantes").value(0));
    }

    @Test
    void osPvDaRacaContinuamAoSubirDeNivelEAoDesfazer() throws Exception {
        criarPovo(pedro);
        criarFaroleira(pedro);
        String marina = "/api/personagens/" + criarPersonagem(pedro, MARINA);

        // Média do d10 (6) + CON 2 + 1 da raça + 2 do efeito
        postar(marina + "/subir-de-nivel", pedro, "{ \"metodoDePv\": \"MEDIA\" }").andExpect(status().isOk())
                .andExpect(jsonPath("$.pvGanhos").value(11));
        postar(marina + "/desfazer-nivel", pedro, "{}").andExpect(status().isOk());
        buscar(marina + "/ficha", pedro).andExpect(jsonPath("$.ficha.pvMaximo").value(15));
    }

    @Test
    void aRacaDoSrdMostraOTextoDosTracosESemContarDeNovo() throws Exception {
        String thorin = "/api/personagens/" + criarPersonagem(pedro, THORIN);
        buscar(thorin + "/caracteristicas", pedro)
                .andExpect(jsonPath("$.daOrigem[*].nome", contains("Visão no Escuro", "Resiliência Anã", "Conhecimento das Pedras",
                        "Treinamento de Combate Anão", "Proficiência com Ferramentas", "Tenacidade Anã", "Abrigo dos Fiéis")))
                .andExpect(jsonPath("$.daOrigem[0].chave").value("raca/anao-da-colina/Visão no Escuro"))
                .andExpect(jsonPath("$.daOrigem[6].chave").value("antecedente/acolito/Abrigo dos Fiéis"))
                .andExpect(jsonPath("$.daOrigem[*].contadores[*]", hasSize(0)));
        // 10 do dado + 3 de CON + 1 da Tenacidade, uma vez só
        buscar(thorin + "/ficha", pedro).andExpect(jsonPath("$.ficha.pvMaximo").value(14));
    }

    @Test
    void aCopiaDeUmaRacaDoSrdTemOsMesmosNumeros() throws Exception {
        var anao = buscar(RACAS, pedro);
        String dados = tools.jackson.databind.json.JsonMapper.shared().writeValueAsString(
                ((java.util.List<?>) ler(anao, "$[?(@.codigo == 'anao-da-colina')].dados")).getFirst());
        postar(RACAS, pedro, "{ \"nome\": \"Anão da Serra\", \"dados\": " + dados + " }").andExpect(status().isCreated())
                .andExpect(jsonPath("$.dados.ensina").value(containsString("Anão, Comum")));

        long copia = criarPersonagem(pedro, THORIN.replace("anao-da-colina", "proprio-anao-da-serra"));
        long original = criarPersonagem(pedro, THORIN);

        String fichaOriginal = ler(buscar("/api/personagens/" + original + "/ficha", pedro), "$.ficha").toString();
        org.assertj.core.api.Assertions.assertThat(ler(buscar("/api/personagens/" + copia + "/ficha", pedro), "$.ficha").toString())
                .isEqualTo(fichaOriginal);
    }

    // ---------- Quem vê ----------

    @Test
    void aRacaEOAntecedenteDeOutraPessoaNaoServemNemAparecem() throws Exception {
        String ana = novoJogador("Ana");
        long povo = criarPovo(ana);
        criarFaroleira(ana);

        buscar("/api/conteudos/" + povo, pedro).andExpect(status().isNotFound());
        postar("/api/personagens", pedro, MARINA).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros", hasItem("Raça não existe: proprio-povo-do-sal")))
                .andExpect(jsonPath("$.erros", hasItem("Antecedente não existe: proprio-faroleira")));
    }

    @Test
    void apagarOuSairDaCampanhaNaoQuebraQuemJaUsa() throws Exception {
        String ana = novoJogador("Ana");
        var campanha = postar("/api/campanhas", ana, "{ \"nome\": \"A Costa\" }");
        postar("/api/convites/" + ler(campanha, "$.codigoDeConvite"), pedro, "{}").andExpect(status().isOk());
        long povo = criarPovo(ana);
        long faroleira = criarFaroleira(ana);
        for (long conteudo : new long[] {povo, faroleira}) {
            banco.update("insert into conteudo_na_campanha (conteudo_id, campanha_id, situacao) values (?, ?, 'APROVADO')",
                    conteudo, id(campanha));
        }
        long marina = criarPersonagem(pedro, MARINA);

        banco.update("delete from conteudo_na_campanha");
        fichaDaMarina(marina);

        apagar("/api/conteudos/" + povo, ana).andExpect(status().isNoContent());
        apagar("/api/conteudos/" + faroleira, ana).andExpect(status().isNoContent());
        fichaDaMarina(marina);
        buscar("/api/personagens/" + marina + "/ataques", pedro).andExpect(status().isOk());
        buscar("/api/personagens/" + marina + "/inventario", pedro).andExpect(status().isOk());
        buscar("/api/personagens/" + marina + "/caracteristicas", pedro).andExpect(jsonPath("$.daOrigem", hasSize(2)));
        // Num personagem novo, não entra mais
        postar("/api/personagens", pedro, MARINA).andExpect(status().isUnprocessableContent());
    }

    // ---------- O que não serve ----------

    @Test
    void recusaComExplicacaoOQueNaoServe() throws Exception {
        postar(RACAS, pedro, POVO_DO_SAL.replace("\"FORCA\": 2", "\"FORCA\": 9").replace("\"comum\"", "\"klingon\"")
                .replace("\"deslocamento\": 35", "\"deslocamento\": 900"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros", hasItems("O bônus de cada atributo vai de -2 a +4", "Um dos idiomas não existe",
                        "O deslocamento vai de 0 a 36 m")));
        postar(ANTECEDENTES, pedro, FAROLEIRA.replace("ferramentas-de-navegacao", "sabre-de-luz"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]").value("Uma das ferramentas não existe"));
    }

    @Test
    void osIdiomasEAsFerramentasDoFormularioVemDoCompendio() throws Exception {
        buscar("/api/compendio/idiomas", null).andExpect(jsonPath("$", hasSize(16)));
        buscar("/api/compendio/ferramentas", null).andExpect(jsonPath("$[*].codigo", hasItem("lira")));
    }
}
