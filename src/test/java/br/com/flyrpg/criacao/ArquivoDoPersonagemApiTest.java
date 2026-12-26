package br.com.flyrpg.criacao;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

class ArquivoDoPersonagemApiTest extends ApiTest {

    /** O que não é do personagem em si: a mesa onde ele joga, e as rolagens que já aconteceram. */
    private static final Set<String> FORA_DA_COPIA = Set.of("personagem_op", "membro_campanha", "combatente", "mapa_ficha", "tesouro_entregue", "rolagem");

    private String pedro;
    private String ana;

    @BeforeEach
    void entrar() throws Exception {
        pedro = novoJogador("Pedro");
        ana = novoJogador("Ana");
    }

    private void criar(String token, String tipo, String json) throws Exception {
        postar("/api/conteudos?tipo=" + tipo, token, json).andExpect(status().isCreated());
    }

    /** Uma clériga com raça, domínio, magia, talento e item próprios, e tudo o que se guarda preenchido. */
    private long marola(String token) throws Exception {
        criar(token, "MAGIA", """
                { "nome": "Onda de Sal", "dados": { "circulo": 1, "escola": "EVOCACAO", "concentracao": true, "classes": ["clerigo"],
                  "tempo": "1 ação", "alcance": "Pessoal", "duracao": "1 minuto", "componentes": "V", "descricao": "Uma onda." } }""");
        criar(token, "RACA", """
                { "nome": "Povo do Sal", "dados": { "tamanho": "MEDIO", "deslocamento": 30, "bonusDeAtributo": { "SABEDORIA": 2 },
                  "pericias": ["NATUREZA"], "saberes": { "idiomas": ["comum"], "idiomasAEscolher": 1 } },
                  "efeitos": [{ "tipo": "RESISTENCIA", "alvo": "FRIO" }] }""");
        criar(token, "SUBCLASSE", """
                { "nome": "Domínio da Maré", "dados": { "classe": "clerigo", "descricao": "O mar responde.",
                  "magias": { "1": ["proprio-onda-de-sal"] },
                  "caracteristicas": [{ "codigo": "voz-da-mare", "nome": "Voz da Maré", "nivel": 1, "descricao": "Escolha um tom.",
                    "usos": { "faixas": { "1": 3 }, "descanso": "LONGO" },
                    "escolha": { "tipo": "OPCAO", "quantas": { "1": 1 }, "opcoes": [
                      { "codigo": "calma", "nome": "Calma", "descricao": "Baixa." }, { "codigo": "ressaca", "nome": "Ressaca", "descricao": "Alta." }] } }] } }""");
        criar(token, "TALENTO", """
                { "nome": "Pés de Convés", "dados": { "descricao": "Não cai.", "minimos": {} }, "efeitos": [{ "tipo": "INICIATIVA", "valor": 2 }] }""");
        criar(token, "ITEM", """
                { "nome": "Concha do Farol", "dados": { "pesoEmLibras": 1 }, "efeitos": [{ "tipo": "PV", "valor": 3 }] }""");

        long id = criarPersonagem(token, """
                { "nome": "Marola", "raca": "proprio-povo-do-sal", "classe": "clerigo", "antecedente": "acolito",
                  "metodo": "VALORES_PADRAO", "periciasDaClasse": ["MEDICINA", "HISTORIA"],
                  "atributos": { "forca": 14, "destreza": 10, "constituicao": 13, "inteligencia": 8, "sabedoria": 15, "carisma": 12 },
                  "equipamento": { "classe": [{ "opcao": 0 }, { "opcao": 0 }, { "opcao": 0 }, { "opcao": 0 }, { "opcao": 0, "livres": ["amuleto-sagrado"] }],
                    "antecedente": [{ "opcao": 0, "livres": ["amuleto-sagrado"] }] } }""");
        String url = "/api/personagens/" + id;
        trocar(url + "/subclasse", token, "{ \"subclasse\": \"proprio-dominio-da-mare\" }").andExpect(status().isOk());
        trocar(url + "/magias", token, """
                { "truques": ["luz", "orientacao", "chama-sagrada"], "magias": ["bencao", "comando"] }""").andExpect(status().isOk());
        trocar(url + "/saberes", token, """
                { "idiomas": ["anao", "Língua das Gaivotas"], "ferramentas": ["flauta"] }""").andExpect(status().isOk());
        postar(url + "/inventario/itens", token, "{ \"codigo\": \"proprio-concha-do-farol\", \"quantidade\": 1 }").andExpect(status().isOk());
        postar(url + "/diario", token, "{ \"titulo\": \"O porto\", \"texto\": \"Ninguém dorme no cais.\" }").andExpect(status().isCreated());
        // O que levaria muitos passos de jogo para chegar
        banco.update("insert into talento_do_personagem values (?, 'proprio-pes-de-conves')", id);
        banco.update("insert into escolha_do_personagem values (?, 'proprio-dominio-da-mare/voz-da-mare', 'ressaca', 0)", id);
        banco.update("insert into uso_de_caracteristica values (?, 'proprio-dominio-da-mare/voz-da-mare', 2, false)", id);
        banco.update("insert into espaco_de_magia_usado (personagem_id, circulo, usados, de_pacto) values (?, 1, 1, false)", id);
        banco.update("insert into condicao_ativa values (?, 'ENVENENADO')", id);
        banco.update("insert into classe_do_personagem (personagem_id, posicao, classe, nivel, subclasse, dados_de_vida_gastos)"
                + " values (?, 0, 'guerreiro', 1, null, 1)", id);
        banco.update("insert into nivel_desfazivel (personagem_id, nivel, antes) values (?, 2, '{\"pvBase\": 8}')", id);
        banco.update("insert into retrato values (?, 'image/png', decode('89504e470d0a1a0a', 'hex'), now())", id);
        banco.update("update item_inventario set em_uso = true where personagem_id = ? and codigo = 'proprio-concha-do-farol'", id);
        banco.update("""
                update personagem_dnd5e set nivel = 2, pv_base = 15, pv_atual = 7, pv_temporario = 4, exaustao = 1, inspiracao = true, avanco = 'XP',
                  xp = 320, pp = 5, pc = 2, pe = 1, pl = 3, dados_de_vida_gastos = 1, sucessos_contra_morte = 1, falhas_contra_morte = 2,
                  concentrando_em = 'proprio-onda-de-sal' where personagem_id = ?""", id);
        return id;
    }

    private List<String> linhas(String tabela, long personagem) {
        return banco.queryForList("select (to_jsonb(t) - 'id' - 'personagem_id' - 'nome' - 'criado_em' - 'atualizado_em')::text from "
                + tabela + " t where " + (tabela.equals("personagem") ? "id" : "personagem_id") + " = ? order by 1", String.class, personagem);
    }

    @Test
    void aCopiaTemTudoEmTodasAsTabelas() throws Exception {
        long marola = marola(pedro);
        ResultActions feita = postar("/api/personagens/" + marola + "/copias", pedro, "{}").andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Marola (cópia)"));
        long copia = ArquivoDoPersonagemApiTest.<Integer>ler(feita, "$.id").longValue();

        List<String> tabelas = banco.queryForList("select table_name from information_schema.columns"
                + " where table_schema = 'public' and column_name = 'personagem_id'", String.class);
        tabelas.removeAll(FORA_DA_COPIA);
        tabelas.add("personagem");
        assertThat(tabelas).hasSizeGreaterThan(12);
        for (String tabela : tabelas) {
            // Uma tabela nova do personagem cai aqui: ponha um exemplo dela em marola() e copie em PersonagemNoBanco
            assertThat(linhas(tabela, marola)).as(tabela).isNotEmpty();
            assertThat(linhas(tabela, copia)).as(tabela).isEqualTo(linhas(tabela, marola));
        }
        // A cópia é outro personagem: mexer nela não mexe no primeiro
        apagar("/api/personagens/" + copia, pedro).andExpect(status().isNoContent());
        assertThat(linhas("item_inventario", marola)).isNotEmpty();
    }

    @Test
    void duplicarEExportarSaoSoDoDono() throws Exception {
        long thorin = criarPersonagem(pedro, THORIN);
        postar("/api/personagens/" + thorin + "/copias", ana, "{}").andExpect(status().isForbidden());
        buscar("/api/personagens/" + thorin + "/exportacao", ana).andExpect(status().isForbidden());
        buscar("/api/personagens", ana).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void aCopiaPodeTerOutroNome() throws Exception {
        long thorin = criarPersonagem(pedro, THORIN);
        postar("/api/personagens/" + thorin + "/copias", pedro, "{ \"nome\": \" Balur \" }")
                .andExpect(status().isCreated()).andExpect(jsonPath("$.nome").value("Balur"));
        postar("/api/personagens/" + thorin + "/copias", pedro, "{ \"nome\": \"%s\" }".formatted("x".repeat(61)))
                .andExpect(status().isUnprocessableContent());
    }

    @Test
    void oNomeCompridoDaCopiaCabe() {
        assertThat(ArquivoDoPersonagemService.nomeDaCopia("Thorin")).isEqualTo("Thorin (cópia)");
        assertThat(ArquivoDoPersonagemService.nomeDaCopia("Thorin (cópia)")).isEqualTo("Thorin (cópia)");
        assertThat(ArquivoDoPersonagemService.nomeDaCopia("x".repeat(60))).hasSize(60).endsWith(" (cópia)");
    }

    @Test
    void oArquivoAbreEmOutraContaComOConteudoProprio() throws Exception {
        long marola = marola(pedro); // os códigos já são de Pedro: na conta de Ana todos mudam, e a ficha não pode se perder
        String url = "/api/personagens/" + marola;
        String arquivo = buscar(url + "/exportacao", pedro).andExpect(status().isOk())
                .andExpect(jsonPath("$.conteudos[*].nome", containsInAnyOrder("Povo do Sal", "Domínio da Maré", "Onda de Sal",
                        "Pés de Convés", "Concha do Farol")))
                .andReturn().getResponse().getContentAsString();

        ResultActions importado = postar("/api/personagens/importacao", ana, arquivo).andExpect(status().isCreated())
                .andExpect(jsonPath("$.avisos", hasSize(0)))
                .andExpect(jsonPath("$.conteudosNovos", hasSize(5)));
        String dela = "/api/personagens/" + ler(importado, "$.personagem.id");

        for (String parte : List.of("$.ficha", "$.personagem.pvAtual", "$.personagem.nomeDasClasses", "$.personagem.raca.nome")) {
            assertThat(ArquivoDoPersonagemApiTest.<Object>ler(buscar(dela + "/ficha", ana), parte)).as(parte)
                    .isEqualTo(ler(buscar(url + "/ficha", pedro), parte));
        }
        for (String parte : List.of("/estado", "/diario")) {
            String antes = buscar(url + parte, pedro).andReturn().getResponse().getContentAsString();
            String depois = buscar(dela + parte, ana).andReturn().getResponse().getContentAsString();
            assertThat(semIdENemCodigo(depois)).as(parte).isEqualTo(semIdENemCodigo(antes));
        }
        buscar(dela + "/caracteristicas", ana).andExpect(jsonPath("$.classes[0].subclasse.nome").value("Domínio da Maré"))
                .andExpect(jsonPath("$..escolha.escolhidas[*].codigo", contains("ressaca")))
                .andExpect(jsonPath("$..contadores[?(@.nome == 'Voz da Maré')].restantes", contains(1)));
        buscar(dela + "/magias", ana).andExpect(jsonPath("$.magias[*].codigo", containsInAnyOrder("bencao", "comando")))
                .andExpect(jsonPath("$.sempre[*].nome", hasItem("Onda de Sal")))
                .andExpect(jsonPath("$.concentrandoEm.nome").value("Onda de Sal"));
        buscar(dela + "/inventario", ana).andExpect(jsonPath("$.itens[?(@.nome == 'Concha do Farol')].vestido", contains(true)));
        // O que veio junto agora é dela, e o de Pedro continua dele
        buscar("/api/conteudos?tipo=RACA", ana).andExpect(jsonPath("$[?(@.nome == 'Povo do Sal')].origem", contains("MEU")));
    }

    @Test
    void aEscolhaRecusadaDeUmaSubclasseQueGanhouOutroCodigoTambemViraAviso() throws Exception {
        long marola = marola(pedro); // os códigos já são de Pedro: na conta de Ana, ganham um final sorteado
        postar("/api/personagens/importacao", ana, exportado(marola, pedro).replace("[\"ressaca\"]", "[\"tempestade\"]"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.avisos", contains(containsString("Escolha de novo: Voz da Maré"))));
    }

    private static String semIdENemCodigo(String json) {
        return json.replaceAll("\"id\":\\d+", "").replaceAll("proprio-[a-z0-9-]+", "proprio")
                .replaceAll("\"(criadoEm|atualizadoEm)\":\"[^\"]+\"", "");
    }

    @Test
    void importarNaPropriaContaNaoRepeteOConteudo() throws Exception {
        long marola = marola(pedro);
        String arquivo = buscar("/api/personagens/" + marola + "/exportacao", pedro).andReturn().getResponse().getContentAsString();
        postar("/api/personagens/importacao", pedro, arquivo).andExpect(status().isCreated())
                .andExpect(jsonPath("$.conteudosNovos", hasSize(0))).andExpect(jsonPath("$.avisos", hasSize(0)));
        buscar("/api/conteudos?tipo=TALENTO", pedro).andExpect(jsonPath("$[?(@.nome == 'Pés de Convés')]", hasSize(1)));
    }

    @Test
    void umCodigoInventadoNaoTrazOConteudoDeOutraPessoa() throws Exception {
        criar(pedro, "ITEM", """
                { "nome": "Segredo do Mestre", "dados": { "pesoEmLibras": 1, "descricao": "O vilão é o prefeito." } }""");
        criar(pedro, "RACA", """
                { "nome": "Povo Escondido", "dados": { "tamanho": "MEDIO", "deslocamento": 30, "bonusDeAtributo": { "FORCA": 2 } } }""");
        String arquivo = exportado(criarPersonagem(ana, THORIN), ana);

        postar("/api/personagens/importacao", ana, arquivo.replace("anao-da-colina", "proprio-povo-escondido"))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros", hasItem(containsString("não veio no arquivo"))));
        ResultActions importado = postar("/api/personagens/importacao", ana, arquivo.replace("\"itens\":[]", """
                "itens":[{ "codigo": "proprio-segredo-do-mestre", "nome": "Caixa", "categoria": "PROPRIO", "pesoEmLibras": 2, "quantidade": 1 }]"""))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.avisos", contains("Caixa veio só com o nome e o peso")));
        long id = ArquivoDoPersonagemApiTest.<Integer>ler(importado, "$.personagem.id").longValue();
        assertThat(buscar("/api/personagens/" + id + "/inventario", ana).andReturn().getResponse().getContentAsString()).doesNotContain("prefeito");
        assertThat(exportado(id, ana)).doesNotContain("prefeito");
    }

    private String exportado(long id, String token) throws Exception {
        return buscar("/api/personagens/" + id + "/exportacao", token).andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
    }

    @Test
    void oQueNaoServeVoltaComoAvisoParaEscolherDeNovo() throws Exception {
        String arquivo = exportado(criarPersonagem(ana, ELARA), ana)
                .replace("\"magias\":[]", "\"magias\":[{ \"classe\": \"mago\", \"magia\": \"curar-ferimentos\", \"truque\": false }]")
                .replace("\"talentos\":[]", "\"talentos\":[\"voar-sem-asas\"]")
                .replace("\"subclasse\":null", "\"subclasse\":\"campeao\"")
                .replace("\"itens\":[]", "\"itens\":[{ \"codigo\": \"espada-lunar\", \"nome\": \"Espada lunar\", \"quantidade\": 1 }]");
        postar("/api/personagens/importacao", ana, arquivo).andExpect(status().isCreated())
                .andExpect(jsonPath("$.avisos", hasSize(4)))
                .andExpect(jsonPath("$.avisos", hasItem(containsString("voar-sem-asas"))))
                .andExpect(jsonPath("$.avisos", hasItem(containsString("Espada lunar ficou de fora"))));
    }

    @Test
    void arquivoErradoDizOQueArrumarENaoCriaNada() throws Exception {
        String arquivo = exportado(criarPersonagem(ana, THORIN), ana);
        erro("", "O arquivo está vazio");
        erro("{ \"personagem\": ", "O arquivo não está certo");
        erro("{ \"formato\": \"flyrpg-conteudo\", \"conteudos\": [] }", "Este arquivo é de conteúdo");
        erro("[1, 2]", "Não achei o personagem");
        erro(arquivo.replace("\"versao\":1", "\"versao\":9"), "versão mais nova");
        erro(arquivo.replace("\"forca\":15", "\"forca\":99"), "Cada atributo vai de 1 a 30");
        erro(arquivo.replace("\"nivel\":1", "\"nivel\":21"), "O nível de Guerreiro vai de 1 a 20");
        erro(arquivo.replace("\"classe\":\"guerreiro\"", "\"classe\":\"piloto\""), "Classe não existe: piloto");
        erro(arquivo.replace("\"pvBase\":10", "\"pvBase\":500"), "O pvBase");
        erro(arquivo.replace("\"xp\":0", "\"expe\":0"), "O campo \"expe\" não existe");
        erro(arquivo.replace("\"xp\":0", "\"xp\":\"muito\""), "\"xp\" está num formato inválido");
        erro(arquivo.replace("\"po\":0", "\"po\":-4"), "moedas");
        erro(arquivo.replace("\"talentos\":[]", "\"talentos\":[null]"), "valor vazio");
        erro(arquivo.replace("\"ATLETISMO\"", "\"VOAR\""), "VOAR");
        erro(arquivo.replace("\"retrato\":null", "\"retrato\":\"PGh0bWw+\""), "Use uma imagem");
        erro(arquivo.replace("\"conteudos\":[]", "\"conteudos\":[{ \"tipo\": \"MONSTRO\", \"codigo\": \"proprio-x\", \"nome\": \"X\" }]"), "não usa conteúdo");
        erro(arquivo.replace("\"conteudos\":[]", "\"conteudos\":[{ \"tipo\": \"ITEM\", \"codigo\": \"proprio-x\" }]"), "Dê um nome");
        buscar("/api/personagens", ana).andExpect(jsonPath("$", hasSize(1)));
        buscar("/api/conteudos?tipo=ITEM", ana).andExpect(jsonPath("$[?(@.origem == 'MEU')]", hasSize(0)));
    }

    private void erro(String arquivo, String motivo) throws Exception {
        String resposta = postar("/api/personagens/importacao", ana, arquivo).andExpect(status().isUnprocessableContent())
                .andReturn().getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
        assertThat(String.join("; ", com.jayway.jsonpath.JsonPath.<List<String>>read(resposta, "$.erros"))).contains(motivo);
    }
}
