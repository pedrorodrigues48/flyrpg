package br.com.flyrpg.op;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

class AgenteApiTest extends ApiTest {

    private static final String RUI = """
            { "nome": "Rui", "conceito": "Ex-soldado", "origem": "militar", "classe": "COMBATENTE",
              "atributos": { "agilidade": 2, "forca": 3, "intelecto": 1, "presenca": 1, "vigor": 2 },
              "pericias": ["LUTA", "FORTITUDE", "ATLETISMO", "INICIATIVA"],
              "itens": [{ "codigo": "machado", "quantidade": 1 }, { "codigo": "protecao-leve", "quantidade": 1 }] }
            """;

    private String pedro;

    @BeforeEach
    void entrar() throws Exception {
        pedro = novoJogador("Pedro");
    }

    private String url(ResultActions agente) throws Exception {
        return "/api/op/agentes/" + ler(agente, "$.id");
    }

    private String rui() throws Exception {
        return url(postar("/api/op/agentes", pedro, RUI).andExpect(status().isCreated()));
    }

    private String pronto(String codigo) throws Exception {
        return url(postar("/api/op/agentes/prontos/" + codigo, pedro, "{}").andExpect(status().isCreated()));
    }

    // ---------- Criar ----------

    @Test
    void criaComAFichaCalculada() throws Exception {
        buscar(rui(), pedro).andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Rui")).andExpect(jsonPath("$.nomeDaClasse").value("Combatente"))
                .andExpect(jsonPath("$.ficha.nex").value(5))
                .andExpect(jsonPath("$.ficha.maximos.pv").value(22)).andExpect(jsonPath("$.escolhas.recursos.pv").value(22))
                .andExpect(jsonPath("$.ficha.maximos.pe").value(3)).andExpect(jsonPath("$.ficha.maximos.sanidade").value(12))
                .andExpect(jsonPath("$.ficha.defesa").value(17))
                .andExpect(jsonPath("$.ficha.ataques[0].teste.dados").value(3))
                .andExpect(jsonPath("$.ficha.ataques[0].dano").value("1d8+3"))
                .andExpect(jsonPath("$.habilidades[*].nome", hasItem("Ataque Especial")))
                .andExpect(jsonPath("$.proximoNex.escolheTrilha").value(true));
    }

    @Test
    void recusaDizendoTudoQueFalta() throws Exception {
        postar("/api/op/agentes", pedro, "{ \"nome\": \" \" }").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros", contains("Dê um nome ao agente", "Distribua os atributos", "Escolha a classe", "Escolha a origem")));
    }

    @Test
    void aPreviaMostraOQueJaDaParaCalcular() throws Exception {
        postar("/api/op/agentes/previa", pedro, "{}").andExpect(status().isOk())
                .andExpect(jsonPath("$.pontosDeAtributo").value(4))
                .andExpect(jsonPath("$.errosDeAtributo[0]").value("Falta distribuir 4 pontos de atributo")).andExpect(jsonPath("$.ficha").isEmpty());
        postar("/api/op/agentes/previa", pedro, """
                { "classe": "OCULTISTA", "atributos": { "agilidade": 1, "forca": 1, "intelecto": 3, "presenca": 3, "vigor": 1 } }
                """).andExpect(jsonPath("$.ficha.maximos.pv").value(13)).andExpect(jsonPath("$.pericias.total").value(8))
                .andExpect(jsonPath("$.rituais").value(3)).andExpect(jsonPath("$.peritas").value(0))
                .andExpect(jsonPath("$.ficha.atributos.INTELECTO.dados").value(3));
        buscar("/api/op/agentes", pedro).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void osTresProntosSaemProntosParaJogar() throws Exception {
        List<String> codigos = ler(buscar("/api/op/agentes/prontos", pedro), "$[*].codigo");
        assertThat(codigos).containsExactly("combatente", "especialista", "ocultista");
        for (String codigo : codigos) {
            ResultActions agente = buscar(pronto(codigo), pedro).andExpect(status().isOk())
                    .andExpect(jsonPath("$.ficha.carga.sobrecarregado").value(false))
                    .andExpect(jsonPath("$.ficha.ataques[?(@.sabeUsar == false)]", hasSize(0)));
            assertThat(AgenteApiTest.<Integer>ler(agente, "$.escolhas.recursos.pv")).isEqualTo(ler(agente, "$.ficha.maximos.pv"));
        }
        buscar("/api/op/agentes", pedro).andExpect(jsonPath("$[*].nome", contains("Clara Medeiros", "Davi Moura", "Rui Nogueira")));
    }

    // ---------- Um sistema não entra no outro ----------

    @Test
    void cadaSistemaSoVeOsSeus() throws Exception {
        String agente = rui();
        long thorin = criarPersonagem(pedro, THORIN);
        String id = agente.substring(agente.lastIndexOf('/') + 1);
        buscar("/api/personagens", pedro).andExpect(jsonPath("$[*].nome", contains("Thorin")));
        buscar("/api/op/agentes", pedro).andExpect(jsonPath("$[*].nome", contains("Rui")));
        buscar("/api/personagens/" + id, pedro).andExpect(status().isNotFound());
        buscar("/api/op/agentes/" + thorin, pedro).andExpect(status().isNotFound());
        buscar("/api/personagens/" + id + "/sistema", pedro).andExpect(jsonPath("$.sistema").value("OP"));
        buscar("/api/personagens/" + thorin + "/sistema", pedro).andExpect(jsonPath("$.sistema").value("DND_5E"));
        buscar("/api/inicio/sistemas", pedro).andExpect(jsonPath("$[1].personagens").value(1));
        buscar("/api/inicio?sistema=OP", pedro).andExpect(status().isOk())
                .andExpect(jsonPath("$.personagens[0].pvMaximo").value(22));
    }

    @Test
    void ninguemAbreOAgenteDosOutros() throws Exception {
        String agente = rui();
        String caio = novoJogador("Caio");
        buscar(agente, caio).andExpect(status().isForbidden());
        postar(agente + "/recursos", caio, "{ \"acao\": \"DANO\", \"valor\": 5 }").andExpect(status().isForbidden());
    }

    // ---------- Recursos, condições e descanso ----------

    @Test
    void danoMorrendoESocorro() throws Exception {
        String agente = rui();
        postar(agente + "/recursos", pedro, "{ \"acao\": \"DANO\", \"valor\": 30 }").andExpect(status().isOk())
                .andExpect(jsonPath("$.escolhas.recursos.pv").value(0)).andExpect(jsonPath("$.escolhas.recursos.morte.ativa").value(true))
                .andExpect(jsonPath("$.ficha.machucado").value(true));
        postar(agente + "/recursos", pedro, "{ \"acao\": \"ESTABILIZAR\" }").andExpect(jsonPath("$.escolhas.recursos.morte.ativa").value(false));
        postar(agente + "/recursos", pedro, "{ \"acao\": \"GASTAR_PE\", \"valor\": 9 }").andExpect(status().isBadRequest());
        // Ficou guardado
        buscar(agente, pedro).andExpect(jsonPath("$.escolhas.recursos.pv").value(0));
    }

    @Test
    void condicaoRepetidaPioraESaiComUmToque() throws Exception {
        String agente = rui();
        postar(agente + "/condicoes", pedro, "{ \"condicao\": \"FATIGADO\" }").andExpect(jsonPath("$.ficha.defesa").value(15));
        postar(agente + "/condicoes", pedro, "{ \"condicao\": \"FATIGADO\" }").andExpect(jsonPath("$.condicoes[*].codigo", contains("EXAUSTO")));
        apagar(agente + "/condicoes/EXAUSTO", pedro).andExpect(jsonPath("$.condicoes", hasSize(0)));
    }

    @Test
    void dormirERelaxar() throws Exception {
        String agente = rui();
        postar(agente + "/recursos", pedro, "{ \"acao\": \"DANO\", \"valor\": 10 }");
        postar(agente + "/recursos", pedro, "{ \"acao\": \"PERDER_SANIDADE\", \"valor\": 5 }");
        postar(agente + "/descansos", pedro, "{ \"acoes\": [\"DORMIR\", \"RELAXAR\"], \"conforto\": \"LUXUOSO\", \"relaxando\": 2 }")
                .andExpect(jsonPath("$.escolhas.recursos.pv").value(15)).andExpect(jsonPath("$.escolhas.recursos.sanidade").value(12));
        postar(agente + "/descansos", pedro, "{}").andExpect(status().isUnprocessableContent());
    }

    // ---------- Itens ----------

    @Test
    void itensMudamAFicha() throws Exception {
        String agente = rui();
        ResultActions com = postar(agente + "/itens", pedro, "{ \"codigo\": \"mochila-militar\", \"quantidade\": 1 }")
                .andExpect(jsonPath("$.ficha.carga.limite").value(17));
        String id = AgenteApiTest.<List<String>>ler(com, "$.itens[?(@.item.codigo == 'mochila-militar')].item.id").getFirst();
        mudar(agente + "/itens/" + id, "{ \"emUso\": false }").andExpect(jsonPath("$.ficha.carga.limite").value(15));
        apagar(agente + "/itens/" + id, pedro).andExpect(jsonPath("$.itens", hasSize(2)));
        apagar(agente + "/itens/" + id, pedro).andExpect(status().isNotFound());
        postar(agente + "/itens", pedro, "{ \"nome\": \"Diário rasgado\", \"espacos\": 1, \"quantidade\": 2 }")
                .andExpect(jsonPath("$.itens[2].item.nome").value("Diário rasgado")).andExpect(jsonPath("$.ficha.carga.usada").value(5));
        postar(agente + "/itens", pedro, "{ \"quantidade\": 1 }").andExpect(status().isUnprocessableContent());
    }

    @Test
    void vestimentaAjudaNaPericiaEscolhida() throws Exception {
        String agente = rui();
        ResultActions com = postar(agente + "/itens", pedro, "{ \"codigo\": \"vestimenta\", \"quantidade\": 1 }")
                .andExpect(jsonPath("$.itens[2].pedePericia").value(true));
        String id = ler(com, "$.itens[2].item.id");
        mudar(agente + "/itens/" + id, "{ \"pericia\": \"INTIMIDACAO\" }")
                .andExpect(jsonPath("$.ficha.pericias[?(@.pericia == 'INTIMIDACAO')].teste.bonus", contains(2)));
        mudar(agente + "/itens/" + id, "{ \"pericia\": \"LUTA\" }").andExpect(status().isUnprocessableContent());
    }

    @Test
    void oPrestigioMudaAPatente() throws Exception {
        trocar(rui() + "/prestigio", pedro, "{ \"pontos\": 50 }").andExpect(jsonPath("$.ficha.patente").value("AGENTE_ESPECIAL"));
    }

    // ---------- NEX ----------

    @Test
    void sobeEDesfazSemPerderOQueGanhouDepois() throws Exception {
        String agente = rui();
        postar(agente + "/nex", pedro, "{}").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros", contains("Escolha a trilha")));
        postar(agente + "/nex", pedro, "{ \"trilha\": \"guerreiro\" }").andExpect(jsonPath("$.ficha.nex").value(10))
                .andExpect(jsonPath("$.escolhas.recursos.pv").value(28)).andExpect(jsonPath("$.trilha").value("Guerreiro"))
                .andExpect(jsonPath("$.podeDesfazer").value(true));
        postar(agente + "/itens", pedro, "{ \"codigo\": \"corda\", \"quantidade\": 1 }");
        apagar(agente + "/nex", pedro).andExpect(jsonPath("$.ficha.nex").value(5)).andExpect(jsonPath("$.trilha").isEmpty())
                .andExpect(jsonPath("$.escolhas.recursos.pv").value(22)).andExpect(jsonPath("$.itens", hasSize(3)))
                .andExpect(jsonPath("$.podeDesfazer").value(false));
        apagar(agente + "/nex", pedro).andExpect(status().isUnprocessableContent());
    }

    // ---------- Rolagens ----------

    @Test
    void aPericiaRolaVariosD20EFicaOMaior() throws Exception {
        String agente = rui();
        dados.proximos(4, 17, 9);
        postar(agente + "/pericias/LUTA/rolagens", pedro, "{}").andExpect(status().isOk())
                .andExpect(jsonPath("$.rolagem.expressao").value("3d20+5")).andExpect(jsonPath("$.rolagem.modo").value("FICA_O_MAIOR"))
                .andExpect(jsonPath("$.rolagem.total").value(22))
                .andExpect(jsonPath("$.rolagem.dados[*].descartado", contains(true, false, true)));
        postar(agente + "/pericias/OCULTISMO/rolagens", pedro, "{}").andExpect(status().isUnprocessableContent());
        buscar("/api/rolagens", pedro).andExpect(jsonPath("$[0].descricao").value("Luta"));
    }

    @Test
    void oAtributoSozinhoRolaComAAjudaDoMomento() throws Exception {
        String agente = rui();
        dados.proximos(4, 17, 9, 12);
        postar(agente + "/atributos/FORCA/rolagens", pedro, "{ \"dadosAMais\": 1 }").andExpect(status().isOk())
                .andExpect(jsonPath("$.rolagem.descricao").value("Força"))
                .andExpect(jsonPath("$.rolagem.expressao").value("4d20")).andExpect(jsonPath("$.rolagem.total").value(17));
        dados.proximos(4, 17);
        postar(agente + "/atributos/FORCA/rolagens", pedro, "{ \"dadosAMais\": -3 }")
                .andExpect(jsonPath("$.rolagem.expressao").value("2d20")).andExpect(jsonPath("$.rolagem.total").value(4));
    }

    @Test
    void oPeritoGastaPeESomaUmDado() throws Exception {
        String agente = pronto("especialista");
        dados.proximos(4, 17, 9, 6);
        postar(agente + "/pericias/INVESTIGACAO/rolagens", pedro, "{ \"pe\": 2 }")
                .andExpect(jsonPath("$.rolagem.expressao").value("3d20+1d6+7")).andExpect(jsonPath("$.rolagem.total").value(30))
                .andExpect(jsonPath("$.agente.escolhas.recursos.pe").value(3));
        postar(agente + "/pericias/CRIME/rolagens", pedro, "{ \"pe\": 2 }").andExpect(status().isUnprocessableContent());
        postar(agente + "/pericias/INVESTIGACAO/rolagens", pedro, "{ \"pe\": 3 }").andExpect(status().isUnprocessableContent());
    }

    @Test
    void oCriticoSegueAArma() throws Exception {
        String agente = rui();
        postar(agente + "/itens", pedro, "{ \"codigo\": \"faca\", \"quantidade\": 1 }");
        // Machado: margem 20, ×3
        dados.proximos(1, 19, 2, 5);
        postar(agente + "/ataques", pedro, "{ \"ataque\": 0 }").andExpect(jsonPath("$.critico").value(false))
                .andExpect(jsonPath("$.dano.total").value(8));
        dados.proximos(1, 20, 2, 5, 5, 5);
        postar(agente + "/ataques", pedro, "{ \"ataque\": 0 }").andExpect(jsonPath("$.critico").value(true))
                .andExpect(jsonPath("$.dano.expressao").value("3d8+3")).andExpect(jsonPath("$.dano.total").value(18));
        // Faca: margem 19, ×2
        dados.proximos(1, 19, 2, 3, 3);
        postar(agente + "/ataques", pedro, "{ \"ataque\": 1 }").andExpect(jsonPath("$.critico").value(true))
                .andExpect(jsonPath("$.dano.expressao").value("2d4+3"));
        postar(agente + "/ataques", pedro, "{ \"ataque\": 40 }").andExpect(status().isNotFound());
    }

    @Test
    void oAtaqueEspecialSeDivideEGastaPe() throws Exception {
        String agente = rui();
        dados.proximos(1, 10, 2, 5);
        postar(agente + "/ataques", pedro, "{ \"ataque\": 0, \"especialNoDano\": 5 }").andExpect(status().isOk())
                .andExpect(jsonPath("$.dano.total").value(13)).andExpect(jsonPath("$.agente.escolhas.recursos.pe").value(1));
        postar(agente + "/ataques", pedro, "{ \"ataque\": 0, \"especialNoDano\": 10 }").andExpect(status().isUnprocessableContent());
        postar(agente + "/ataques", pedro, "{ \"ataque\": 0, \"especialNoAtaque\": 3 }").andExpect(status().isUnprocessableContent());
    }

    @Test
    void oRitualCobraPeESanidadeSeOTesteFalha() throws Exception {
        String agente = pronto("ocultista");
        dados.proximos(2, 3, 5, 1, 2, 3);
        postar(agente + "/rituais/eletrocussao/conjuracoes", pedro, "{}").andExpect(status().isOk())
                .andExpect(jsonPath("$.pe").value(1)).andExpect(jsonPath("$.dt").value(21)).andExpect(jsonPath("$.passou").value(false))
                .andExpect(jsonPath("$.sanidadePerdida").value(1)).andExpect(jsonPath("$.dano.total").value(6))
                .andExpect(jsonPath("$.agente.escolhas.recursos.sanidade").value(19))
                .andExpect(jsonPath("$.agente.escolhas.recursos.pe").value(6));
        dados.proximos(20, 3, 5, 1, 2, 3);
        postar(agente + "/rituais/eletrocussao/conjuracoes", pedro, "{}").andExpect(jsonPath("$.passou").value(true))
                .andExpect(jsonPath("$.agente.escolhas.recursos.sanidade").value(19));
        postar(agente + "/rituais/eletrocussao/conjuracoes", pedro, "{ \"forma\": \"DISCENTE\" }")
                .andExpect(status().isUnprocessableContent()).andExpect(jsonPath("$.erros[0]", containsString("limite por turno")));
        postar(agente + "/rituais/luz/conjuracoes", pedro, "{}").andExpect(status().isNotFound());
    }

    // ---------- Arquivo ----------

    @Test
    void duplicaComODiario() throws Exception {
        String agente = rui();
        String id = agente.substring(agente.lastIndexOf('/') + 1);
        postar("/api/personagens/" + id + "/diario", pedro, "{ \"titulo\": \"A casa\", \"texto\": \"Tinha alguém lá\" }").andExpect(status().is2xxSuccessful());
        ResultActions copia = postar(agente + "/copias", pedro, "{}").andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Rui (cópia)")).andExpect(jsonPath("$.ficha.maximos.pv").value(22));
        buscar("/api/personagens/" + ler(copia, "$.id") + "/diario", pedro).andExpect(jsonPath("$[0].titulo").value("A casa"));
    }

    @Test
    void exportaEImportaEmOutraConta() throws Exception {
        String agente = rui();
        postar(agente + "/nex", pedro, "{ \"trilha\": \"guerreiro\" }");
        postar(agente + "/recursos", pedro, "{ \"acao\": \"DANO\", \"valor\": 5 }");
        String arquivo = buscar(agente + "/exportacao", pedro).andExpect(status().isOk())
                .andExpect(jsonPath("$.formato").value("flyrpg-agente")).andReturn().getResponse().getContentAsString();
        assertThat(arquivo).doesNotContain("dono", "email");
        String caio = novoJogador("Caio");
        postar("/api/op/agentes/importacao", caio, arquivo).andExpect(status().isCreated())
                .andExpect(jsonPath("$.avisos", hasSize(0))).andExpect(jsonPath("$.agente.ficha.nex").value(10))
                .andExpect(jsonPath("$.agente.escolhas.recursos.pv").value(23)).andExpect(jsonPath("$.agente.itens", hasSize(2)));
    }

    @Test
    void oArquivoErradoNaoCriaNada() throws Exception {
        String arquivo = buscar(rui() + "/exportacao", pedro).andReturn().getResponse().getContentAsString();
        postar("/api/op/agentes/importacao", pedro, "{ \"personagem\": {} }").andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros[0]", containsString("outro sistema")));
        postar("/api/op/agentes/importacao", pedro, arquivo.replace("\"forca\":3", "\"forca\":30")).andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.erros", contains("Força vai de 0 a 5")));
        postar("/api/op/agentes/importacao", pedro, arquivo.replace("\"militar\"", "\"nada\"")).andExpect(status().isUnprocessableContent());
        postar("/api/op/agentes/importacao", pedro, arquivo.replace("\"machado\"", "\"sabre-de-luz\"")).andExpect(status().isCreated())
                .andExpect(jsonPath("$.avisos", contains("Machado veio só com o nome e os espaços")));
        buscar("/api/op/agentes", pedro).andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void osMeusDadosLevamOAgente() throws Exception {
        rui();
        buscar("/api/contas/eu/dados", pedro).andExpect(jsonPath("$.personagem_op[0].ficha.classe").value("COMBATENTE"));
    }

    @Test
    void oCatalogoTrazTudo() throws Exception {
        buscar("/api/op/catalogo", pedro).andExpect(jsonPath("$.origens", hasSize(26))).andExpect(jsonPath("$.rituais", hasSize(85)))
                .andExpect(jsonPath("$.classes[0].habilidade").value("Ataque Especial")).andExpect(jsonPath("$.pericias", hasSize(28)));
    }

    private ResultActions mudar(String url, String json) throws Exception {
        return api.perform(patch(url).header("Authorization", "Bearer " + pedro).contentType(MediaType.APPLICATION_JSON).content(json));
    }
}
