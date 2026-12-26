package br.com.flyrpg.conteudo;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import com.jayway.jsonpath.JsonPath;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.json.JsonMapper;

/** Importar e exportar: ou entra tudo, ou não entra nada e a pessoa sabe o que arrumar. */
class ArquivoApiTest extends ApiTest {

    private static final String LANTERNA = "{ \"nome\": \"Lanterna\", \"dados\": { \"pesoEmQuilos\": 1 } }";

    @Autowired
    private JsonMapper json;

    private String ana;
    private String pedro;

    @BeforeEach
    void contas() throws Exception {
        ana = novoJogador("Ana");
        pedro = novoJogador("Pedro");
    }

    private static String texto(ResultActions resposta) throws Exception {
        return resposta.andReturn().getResponse().getContentAsString();
    }

    private String exportar(String tipo, String token) throws Exception {
        return texto(buscar("/api/conteudos/exportacao?tipo=" + tipo, token).andExpect(status().isOk()));
    }

    private ResultActions importar(String tipo, String token, String arquivo) throws Exception {
        return postar("/api/conteudos/importacao?tipo=" + tipo, token, arquivo);
    }

    private void recusa(String arquivo, String erro) throws Exception {
        importar("ITEM", pedro, arquivo).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]", containsString(erro)));
    }

    @ParameterizedTest
    @EnumSource(value = TipoDeConteudo.class, names = "CLASSE", mode = EnumSource.Mode.EXCLUDE)
    void oModeloDeCadaTipoImportaComoEsta(TipoDeConteudo tipo) throws Exception {
        String modelo = texto(buscar("/api/conteudos/modelo?tipo=" + tipo, pedro).andExpect(status().isOk()));
        List<String> nomes = JsonPath.read(modelo, "$.conteudos[*].nome");

        importar(tipo.name(), pedro, modelo).andExpect(status().isCreated())
                .andExpect(jsonPath("$.criados", hasSize(nomes.size())))
                .andExpect(jsonPath("$.criados[0].origem").value("MEU"));
    }

    @ParameterizedTest
    @EnumSource(value = TipoDeConteudo.class, names = "CLASSE", mode = EnumSource.Mode.EXCLUDE)
    void oQueSaiDeUmaContaEntraIgualEmOutra(TipoDeConteudo tipo) throws Exception {
        importar(tipo.name(), ana, texto(buscar("/api/conteudos/modelo?tipo=" + tipo, ana))).andExpect(status().isCreated());
        String daAna = exportar(tipo.name(), ana);

        importar(tipo.name(), pedro, daAna).andExpect(status().isCreated());

        assertThat(json.readTree(exportar(tipo.name(), pedro))).isEqualTo(json.readTree(daAna));
    }

    /** O SRD usa todos os campos que existem: se uma cópia dele importa, nenhum campo certo é recusado. */
    @ParameterizedTest
    @EnumSource(value = TipoDeConteudo.class, names = {"RACA", "SUBCLASSE", "ANTECEDENTE", "MAGIA", "ITEM", "MONSTRO", "TALENTO"})
    void umaCopiaDoSrdImporta(TipoDeConteudo tipo) throws Exception {
        List<Map<String, Object>> srd = JsonPath.read(texto(buscar("/api/conteudos?tipo=" + tipo, pedro)), "$[*]");
        var pecas = srd.stream().limit(ArquivoService.MAXIMO_DE_PECAS)
                .map(c -> Map.of("nome", c.get("nome"), "dados", c.get("dados"), "efeitos", c.get("efeitos"))).toList();

        importar(tipo.name(), pedro, json.writeValueAsString(Map.of("conteudos", pecas))).andExpect(status().isCreated());
    }

    @Test
    void soSaiOQueEMeu() throws Exception {
        postar("/api/conteudos?tipo=ITEM", ana, LANTERNA.replace("Lanterna", "Segredo da Ana"));
        int daAna = ler(buscar("/api/conteudos?tipo=ITEM", ana), "$[?(@.origem == 'MEU')].id")
                instanceof List<?> ids ? (int) ids.getFirst() : 0;
        int meu = ler(postar("/api/conteudos?tipo=ITEM", pedro, LANTERNA), "$.id");

        assertThat(exportar("ITEM", pedro)).contains("Lanterna").doesNotContain("Segredo da Ana").doesNotContain("Tocha");
        buscar("/api/conteudos/" + meu + "/exportacao", pedro).andExpect(status().isOk())
                .andExpect(jsonPath("$.formato").value("flyrpg-conteudo"))
                .andExpect(jsonPath("$.versao").value(1))
                .andExpect(jsonPath("$.conteudos[*].nome", contains("Lanterna")))
                .andExpect(jsonPath("$.conteudos[0].tipo").value("ITEM"));
        buscar("/api/conteudos/" + daAna + "/exportacao", pedro).andExpect(status().isNotFound());
        buscar("/api/conteudos/exportacao?tipo=ITEM", null).andExpect(status().isUnauthorized());
    }

    @Test
    void oQueEntraEPrivado() throws Exception {
        importar("ITEM", pedro, "[" + LANTERNA + "]").andExpect(status().isCreated());

        assertThat(texto(buscar("/api/conteudos?tipo=ITEM", ana))).doesNotContain("\"Lanterna\"");
    }

    @Test
    void aceitaALista_UmSozinho_EAMarcaDoBlocoDeNotas() throws Exception {
        importar("ITEM", pedro, LANTERNA).andExpect(status().isCreated());
        importar("ITEM", ana, "\uFEFF[" + LANTERNA + "]").andExpect(status().isCreated());
    }

    @Test
    void importarDuasVezesNaoRepete() throws Exception {
        importar("ITEM", pedro, LANTERNA);

        importar("ITEM", pedro, "[" + LANTERNA.replace("Lanterna", "LANTERNA") + ", " + LANTERNA.replace("Lanterna", "Corda") + "]")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.jaTinha", contains("LANTERNA")))
                .andExpect(jsonPath("$.criados[*].nome", contains("Corda")));
        buscar("/api/conteudos?tipo=ITEM", pedro).andExpect(jsonPath("$[?(@.origem == 'MEU')]", hasSize(2)));
    }

    @Test
    void comUmErroNadaEntraETodosOsErrosAparecem() throws Exception {
        importar("ITEM", pedro, "[" + LANTERNA + ", { \"nome\": \"Pedra\", \"dados\": { \"pesoEmLibras\": -1 } }, { \"dados\": {} }]")
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros", contains("2º (Pedra): Peso não pode ser negativo: item", "3º: Dê um nome")));

        buscar("/api/conteudos?tipo=ITEM", pedro).andExpect(jsonPath("$[?(@.origem == 'MEU')]", hasSize(0)));
    }

    @Test
    void oErroDeEscritaDizALinha() throws Exception {
        recusa("{\n  \"nome\": \"Lanterna\"\n  \"dados\": {}\n}", "na linha 3");
        recusa("{ \"nome\": \"Lanterna\", \"dados\": {}, \"nome\": \"Outra\" }", "um campo aparece duas vezes");
        recusa("", "vazio");
        recusa("oi", "não está certo");
    }

    @Test
    void oArquivoQueNaoServeDizPorQue() throws Exception {
        recusa("{ \"itens\": [] }", "Baixe o modelo");
        recusa("{ \"conteudos\": [] }", "está vazia");
        recusa("{ \"versao\": 2, \"conteudos\": [" + LANTERNA + "] }", "versão mais nova");
        recusa("[1]", "1º: ");
        recusa(LANTERNA.replace("{ \"nome\"", "{ \"tipo\": \"MAGIA\", \"nome\""), "Importe na lista certa");
        recusa(LANTERNA.replace("\"dados\"", "\"dadoss\""), "O campo \"dadoss\" não existe");
        recusa("[" + (LANTERNA + ",").repeat(ArquivoService.MAXIMO_DE_PECAS) + LANTERNA + "]", "até 300 por vez");
    }

    @Test
    void oCampoErradoDentroDosDadosApareceEmVezDeSumir() throws Exception {
        recusa(LANTERNA.replace("pesoEmQuilos", "peso"), "Em \"dados\", o campo \"peso\" não existe");
        String arpao = """
                { "nome": "Arpão", "dados": { "arma": { "categoria": "SIMPLES", "aDistancia": false, "dano": "1d6",
                  "tipoDeDano": "%s", "propriedades": []%s } } }""";
        recusa(arpao.formatted("PERFURANTE", ", \"danoo\": 1"), "Em \"arma\", o campo \"danoo\" não existe");
        recusa(arpao.formatted("FURO", ""), "não aceita \"FURO\". Use um destes: ");
        recusa("{ \"nome\": \"X\", \"dados\": {}, \"efeitos\": [{ \"tipo\": \"SORTE\", \"valor\": 1 }] }", "não aceita \"SORTE\"");
    }

    @Test
    void aSubclasseAchaAMagiaPropriaComOMesmoNome() throws Exception {
        String magia = texto(buscar("/api/conteudos/modelo?tipo=MAGIA", ana));
        String subclasse = """
                { "nome": "Maré", "dados": { "classe": "mago", "descricao": "x", "magias": { "3": ["proprio-onda-de-sal"] },
                  "caracteristicas": [{ "nome": "Maresia", "nivel": 2, "descricao": "y" }] } }""";
        importar("MAGIA", ana, magia).andExpect(status().isCreated());
        importar("SUBCLASSE", ana, subclasse).andExpect(status().isCreated());
        String daAna = exportar("SUBCLASSE", ana);

        importar("SUBCLASSE", pedro, daAna).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]", startsWith("1º (Maré): Magia não existe")));

        String minha = ler(importar("MAGIA", pedro, magia).andExpect(status().isCreated()), "$.criados[0].codigo");
        assertThat(minha).isNotEqualTo("proprio-onda-de-sal");
        importar("SUBCLASSE", pedro, daAna).andExpect(status().isCreated())
                .andExpect(jsonPath("$.criados[0].dados.magias['3']", hasItem(minha)));
        // E o caminho de volta: o código com o final sorteado também acha a magia pelo nome
        String caio = novoJogador("Caio");
        importar("MAGIA", caio, magia).andExpect(status().isCreated());
        importar("SUBCLASSE", caio, exportar("SUBCLASSE", pedro)).andExpect(status().isCreated());
    }
}
