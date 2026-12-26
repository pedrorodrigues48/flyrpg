package br.com.flyrpg.op;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.json.JsonMapper;

/** O que alguém cria para o OP: privado, pedido para a campanha, e com efeito na ficha. */
class ConteudoDoOpApiTest extends ApiTest {

    private static final String FAROLEIRO = """
            { "nome": "Faroleiro", "dados": { "descricao": "Anos sozinho.", "pericias": ["PERCEPCAO", "SOBREVIVENCIA"],
              "poder": { "nome": "Olho na Névoa", "descricao": "Enxerga longe." },
              "efeitos": [{ "tipo": "DEFESA", "valor": 2 }] } }
            """;
    private static final String GANCHO = """
            { "nome": "Gancho", "dados": { "categoria": 0, "dano": "1d6", "margem": 19, "multiplicador": 2,
              "tipoDeDano": "Perfuração", "espacos": 1, "empunhadura": "UMA_MAO", "proficiencia": "ARMAS_SIMPLES",
              "uso": "CORPO_A_CORPO", "agil": false, "arremesso": false } }
            """;
    private static final String SOMBRA = """
            { "nome": "Sombra", "dados": { "vd": 20, "tamanho": "MEDIO", "tipo": "CRIATURA", "elemento": "MORTE", "defesa": 14,
              "pv": 30, "deslocamento": 9, "atributos": { "agilidade": 2, "forca": 1, "intelecto": 0, "presenca": 1, "vigor": 2 } } }
            """;

    @Autowired
    private JsonMapper json;

    private String ana;
    private String pedro;
    private String bia;

    @BeforeEach
    void entrar() throws Exception {
        ana = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        bia = novoJogador("Bia");
    }

    /** Ana mestra para Pedro e Bia. */
    private int mesa(String sistema) throws Exception {
        ResultActions criada = postar("/api/campanhas", ana, "{ \"nome\": \"O Farol\", \"sistema\": \"" + sistema + "\" }")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.sistema").value(sistema));
        String convite = "/api/convites/" + ler(criada, "$.codigoDeConvite");
        postar(convite, pedro, "{}").andExpect(status().isOk());
        postar(convite, bia, "{}").andExpect(status().isOk());
        return ler(criada, "$.id");
    }

    private ResultActions criar(String token, String tipo, String corpo) throws Exception {
        return postar("/api/conteudos?tipo=" + tipo, token, corpo).andExpect(status().isCreated());
    }

    private static String agente(String origem, String arma) {
        return """
                { "nome": "Rui", "origem": "%s", "classe": "COMBATENTE",
                  "atributos": { "agilidade": 2, "forca": 3, "intelecto": 1, "presenca": 1, "vigor": 2 },
                  "pericias": ["LUTA", "FORTITUDE", "ATLETISMO", "INICIATIVA"], "itens": [{ "codigo": "%s", "quantidade": 1 }] }
                """.formatted(origem, arma);
    }

    private ResultActions catalogo(String token) throws Exception {
        return buscar("/api/op/catalogo", token).andExpect(status().isOk());
    }

    // ---------- Criar e usar ----------

    @Test
    void oQueAPessoaCriaEntraNaListaDelaEMudaAFicha() throws Exception {
        String origem = ler(criar(pedro, "ORIGEM", FAROLEIRO), "$.codigo");
        String arma = ler(criar(pedro, "ARMA", GANCHO), "$.codigo");
        assertThat(origem).isEqualTo("proprio-origem-faroleiro");

        catalogo(pedro).andExpect(jsonPath("$.origens[0].nome").value("Faroleiro"))
                .andExpect(jsonPath("$.armas[0].dano").value("1d6"))
                .andExpect(jsonPath("$.proprios[*].origem", contains("MEU", "MEU")));
        catalogo(bia).andExpect(jsonPath("$.proprios", hasSize(0)))
                .andExpect(jsonPath("$.origens[*].nome", not(hasItem("Faroleiro"))));

        postar("/api/op/agentes", pedro, agente(origem, arma)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.origem").value("Faroleiro"))
                .andExpect(jsonPath("$.ficha.defesa").value(14))
                .andExpect(jsonPath("$.ficha.ataques[0].nome").value("Gancho"))
                .andExpect(jsonPath("$.ficha.ataques[0].dano").value("1d6+3"))
                .andExpect(jsonPath("$.habilidades[*].nome", hasItem("Olho na Névoa")));
        // Quem não vê não usa, nem sabendo o código
        postar("/api/op/agentes", bia, agente(origem, arma)).andExpect(status().isUnprocessableContent());
    }

    @Test
    void apagarNaoTiraDeQuemJaUsa() throws Exception {
        ResultActions origem = criar(pedro, "ORIGEM", FAROLEIRO);
        ResultActions arma = criar(pedro, "ARMA", GANCHO);
        ResultActions rui = postar("/api/op/agentes", pedro, agente(ler(origem, "$.codigo"), ler(arma, "$.codigo")));
        String url = "/api/op/agentes/" + ler(rui, "$.id");
        apagar("/api/conteudos/" + ler(origem, "$.id"), pedro).andExpect(status().isNoContent());
        apagar("/api/conteudos/" + ler(arma, "$.id"), pedro).andExpect(status().isNoContent());

        catalogo(pedro).andExpect(jsonPath("$.proprios", hasSize(0)));
        buscar(url, pedro).andExpect(jsonPath("$.ficha.defesa").value(14)).andExpect(jsonPath("$.ficha.ataques[0].nome").value("Gancho"));
        buscar(url + "/nex", pedro).andExpect(status().isOk());
        postar(url + "/itens", pedro, "{ \"codigo\": \"" + ler(arma, "$.codigo") + "\", \"quantidade\": 1, \"espacos\": 0, \"categoria\": 0 }")
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void aTrilhaPropriaDaHabilidadeAoSubir() throws Exception {
        String trilha = ler(criar(pedro, "TRILHA", """
                { "nome": "Muralha", "dados": { "classe": "COMBATENTE", "descricao": "Fica de pé.", "habilidades": [
                  { "nex": 10, "nome": "Pé Firme", "descricao": "Não recua.", "efeitos": [{ "tipo": "PV", "valor": 3 }] }] } }
                """), "$.codigo");
        ResultActions rui = postar("/api/op/agentes", pedro, agente("militar", "machado")).andExpect(status().isCreated());
        int antes = ler(rui, "$.ficha.maximos.pv");

        ResultActions subiu = postar("/api/op/agentes/" + ler(rui, "$.id") + "/nex", pedro, "{ \"trilha\": \"" + trilha + "\" }")
                .andExpect(status().isOk()).andExpect(jsonPath("$.trilha").value("Muralha"))
                .andExpect(jsonPath("$.habilidades[*].nome", hasItem("Pé Firme")));
        // 4 mais o Vigor pelo passo, e 3 do efeito
        assertThat(ConteudoDoOpApiTest.<Integer>ler(subiu, "$.ficha.maximos.pv")).isEqualTo(antes + 6 + 3);
    }

    @Test
    void oErradoVoltaComOsMotivos() throws Exception {
        postar("/api/conteudos?tipo=ARMA", pedro, GANCHO.replace("1d6", "1d6+4")).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros", contains("O dano da arma é só de dados, como 1d8 ou 2d6")));
        // O efeito do D&D não serve aqui
        postar("/api/conteudos?tipo=ARMA", pedro, GANCHO.replace("\"dados\"", "\"efeitos\": [{ \"tipo\": \"CA\", \"valor\": 1 }], \"dados\""))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void umPoderProprioPodePedirOutroPeloNome() throws Exception {
        criar(pedro, "PODER", poder("Casca Grossa", ""));
        String filho = ler(criar(pedro, "PODER", poder("Casca de Ferro", "Casca Grossa")), "$.codigo");
        ResultActions rui = postar("/api/op/agentes", pedro, agente("militar", "machado"));

        buscar("/api/op/agentes/" + ler(rui, "$.id") + "/nex", pedro).andExpect(status().isOk())
                .andExpect(jsonPath("$.poderes['" + filho + "'].falta", contains("Casca Grossa")));
    }

    private static String poder(String nome, String pede) {
        return "{ \"nome\": \"" + nome + "\", \"dados\": { \"tipo\": \"CLASSE\", \"de\": [\"COMBATENTE\"], \"requisito\": \"" + pede
                + "\", \"descricao\": \"\" } }";
    }

    // ---------- Quem vê ----------

    @Test
    void naCampanhaSoDepoisDeOMestreAprovar() throws Exception {
        int campanha = mesa("OP");
        ResultActions origem = criar(pedro, "ORIGEM", FAROLEIRO);
        String pedido = "/api/conteudos/" + ler(origem, "$.id") + "/campanhas/" + campanha;
        trocar(pedido, pedro, "{}").andExpect(jsonPath("$[0].situacao").value("PENDENTE"));
        catalogo(bia).andExpect(jsonPath("$.proprios", hasSize(0)));

        trocar("/api/campanhas/" + campanha + "/conteudos/" + ler(origem, "$.id"), ana, "{}").andExpect(status().isOk());
        catalogo(bia).andExpect(jsonPath("$.proprios[0].origem").value("CAMPANHA"));
        postar("/api/op/agentes", bia, agente(ler(origem, "$.codigo"), "machado")).andExpect(status().isCreated());
    }

    @Test
    void aAmeacaAprovadaNuncaChegaAoJogador() throws Exception {
        int campanha = mesa("OP");
        Integer sombra = ler(criar(ana, "AMEACA", SOMBRA), "$.id");
        trocar("/api/conteudos/" + sombra + "/campanhas/" + campanha, ana, "{}").andExpect(jsonPath("$[0].situacao").value("APROVADO"));

        catalogo(ana).andExpect(jsonPath("$.ameacas[0].nome").value("Sombra"));
        catalogo(pedro).andExpect(jsonPath("$.ameacas", hasSize(0))).andExpect(jsonPath("$.proprios", hasSize(0)));
        buscar("/api/conteudos?tipo=AMEACA", pedro).andExpect(jsonPath("$", hasSize(0)));
        buscar("/api/conteudos/" + sombra, pedro).andExpect(status().isNotFound());
    }

    @Test
    void oConteudoSoVaiParaCampanhaDoMesmoSistema() throws Exception {
        int dnd = mesa("DND_5E");
        int op = mesa("OP");
        Integer daFicha = ler(criar(ana, "ORIGEM", FAROLEIRO), "$.id");
        buscar("/api/conteudos/" + daFicha + "/campanhas", ana).andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].campanhaId").value(op));
        trocar("/api/conteudos/" + daFicha + "/campanhas/" + dnd, ana, "{}").andExpect(status().isUnprocessableContent());
        Integer lanterna = ler(criar(ana, "ITEM", "{ \"nome\": \"Lanterna\", \"dados\": { \"pesoEmQuilos\": 1 } }"), "$.id");
        trocar("/api/conteudos/" + lanterna + "/campanhas/" + op, ana, "{}").andExpect(status().isUnprocessableContent());
    }

    // ---------- Levar para outra conta ----------

    @Test
    void oAgenteLevaOQueUsaParaOutraConta() throws Exception {
        String origem = ler(criar(pedro, "ORIGEM", FAROLEIRO), "$.codigo");
        String arma = ler(criar(pedro, "ARMA", GANCHO), "$.codigo");
        criar(pedro, "RITUAL", """
                { "nome": "Não usado", "dados": { "elemento": "MORTE", "circulo": 1, "execucao": "Padrão", "alcance": "Curto",
                  "duracao": "Cena", "descricao": "" } }
                """);
        ResultActions rui = postar("/api/op/agentes", pedro, agente(origem, arma));
        String arquivo = buscar("/api/op/agentes/" + ler(rui, "$.id") + "/exportacao", pedro).andReturn().getResponse().getContentAsString();
        assertThat(JsonPath.<java.util.List<String>>read(arquivo, "$.conteudos[*].nome")).containsExactlyInAnyOrder("Faroleiro", "Gancho");

        ResultActions chegou = postar("/api/op/agentes/importacao", bia, arquivo).andExpect(status().isCreated())
                .andExpect(jsonPath("$.avisos", hasSize(0))).andExpect(jsonPath("$.conteudos", hasSize(2)))
                .andExpect(jsonPath("$.agente.origem").value("Faroleiro"))
                .andExpect(jsonPath("$.agente.ficha.ataques[0].nome").value("Gancho"));
        // Agora são dela: apagar os de Pedro não muda nada
        assertThat(ConteudoDoOpApiTest.<String>ler(chegou, "$.agente.escolhas.origem")).isNotEqualTo(origem);
        catalogo(bia).andExpect(jsonPath("$.proprios[*].origem", contains("MEU", "MEU")));
        // De novo na mesma conta: não duplica
        postar("/api/op/agentes/importacao", pedro, arquivo).andExpect(status().isCreated()).andExpect(jsonPath("$.conteudos", hasSize(0)));
    }

    @Test
    void oArquivoQueCitaOCodigoDeOutraPessoaNaoTrazOConteudoDela() throws Exception {
        String arma = ler(criar(pedro, "ARMA", GANCHO), "$.codigo");
        ResultActions rui = postar("/api/op/agentes", pedro, agente("militar", arma));
        String arquivo = buscar("/api/op/agentes/" + ler(rui, "$.id") + "/exportacao", pedro).andReturn().getResponse().getContentAsString();
        var semPecas = ((tools.jackson.databind.node.ObjectNode) json.readTree(arquivo));
        semPecas.remove("conteudos");

        postar("/api/op/agentes/importacao", bia, semPecas.toString()).andExpect(status().isCreated())
                .andExpect(jsonPath("$.avisos", contains("Gancho veio só com o nome e os espaços")))
                .andExpect(jsonPath("$.agente.ficha.ataques[*].nome", not(hasItem("Gancho"))));
    }

    @Test
    void apagarAContaNaoQuebraAFichaDosOutros() throws Exception {
        int campanha = mesa("OP");
        ResultActions arma = criar(pedro, "ARMA", GANCHO);
        trocar("/api/conteudos/" + ler(arma, "$.id") + "/campanhas/" + campanha, pedro, "{}");
        trocar("/api/campanhas/" + campanha + "/conteudos/" + ler(arma, "$.id"), ana, "{}").andExpect(status().isOk());
        ResultActions dela = postar("/api/op/agentes", bia, agente("militar", ler(arma, "$.codigo"))).andExpect(status().isCreated());

        postar("/api/contas/eu/apagar", pedro, "{ \"senha\": \"" + SENHA + "\" }").andExpect(status().is2xxSuccessful());
        buscar("/api/op/agentes/" + ler(dela, "$.id"), bia).andExpect(jsonPath("$.ficha.ataques[0].nome").value("Gancho"));
    }
}
