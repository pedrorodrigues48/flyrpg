package br.com.flyrpg.op;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** A campanha com as regras do OP: iniciativa, dano, condições, susto, Escudo do Mestre e NEX para o grupo. */
class CampanhaDoOpApiTest extends ApiTest {

    /** Agilidade 2 (2d20), Iniciativa +5. Resiste 5 a corte e é imune a frio. Garra com crítico em 19, ×3. */
    private static final String VULTO = """
            { "nome": "Vulto", "dados": { "vd": 20, "tamanho": "GRANDE", "tipo": "CRIATURA", "elemento": "MORTE", "defesa": 14,
              "pv": 30, "deslocamento": 9, "atributos": { "agilidade": 2, "forca": 1, "intelecto": 0, "presenca": 1, "vigor": 2 },
              "pericias": { "INICIATIVA": 5 },
              "defesas": [{ "classe": "RESISTENTE", "danos": ["CORTE"], "valor": 5 }, { "classe": "IMUNE", "danos": ["FRIO"], "valor": 0 }],
              "presenca": { "dt": 15, "dano": "2d6", "nexImune": 40 },
              "acoes": [
                { "nome": "Garra", "ataque": { "dados": 2, "bonus": 7, "margem": 19, "multiplicador": 3 }, "dano": "1d8+2", "tipoDeDano": "CORTE" },
                { "nome": "Sussurro", "descricao": "Fala com a voz de alguém." }] } }
            """;

    private String mestre;
    private String pedro;
    private String bia;
    private int campanha;
    private int vulto;
    private String rui;
    private String clara;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        bia = novoJogador("Bia");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"O Farol\", \"sistema\": \"OP\" }");
        campanha = ler(criada, "$.id");
        rui = entrar(pedro, "combatente", ler(criada, "$.codigoDeConvite"));
        clara = entrar(bia, "especialista", ler(criada, "$.codigoDeConvite"));
        vulto = ler(postar("/api/conteudos?tipo=AMEACA", mestre, VULTO).andExpect(status().isCreated()), "$.id");
    }

    /** @return o endereço da ficha */
    private String entrar(String quem, String pronto, String convite) throws Exception {
        int id = ler(postar("/api/op/agentes/prontos/" + pronto, quem, "{}").andExpect(status().isCreated()), "$.id");
        postar("/api/convites/" + convite, quem, "{ \"personagemId\": " + id + " }").andExpect(status().isOk());
        return "/api/op/agentes/" + id;
    }

    private String mesa(String resto) {
        return "/api/campanhas/" + campanha + resto;
    }

    private String doOp(String resto) {
        return "/api/op/campanhas/" + campanha + resto;
    }

    private void comecar() throws Exception {
        postar(mesa("/combate"), mestre, "{ \"incluirGrupo\": true }").andExpect(status().isCreated());
        postar(mesa("/combate/monstros"), mestre, "{ \"monstroId\": " + vulto + ", \"quantidade\": 1 }").andExpect(status().isOk());
    }

    private int idDe(String nome) throws Exception {
        List<Integer> ids = ler(buscar(mesa("/combate"), mestre), "$.combatentes[?(@.nome == '" + nome + "')].id");
        return ids.getFirst();
    }

    private ResultActions dano(String quem, int valor, String tipo) throws Exception {
        return postar(doOp("/combate/dano"), mestre, "{ \"alvos\": [{ \"combatenteId\": " + idDe(quem) + " }], \"danos\": [{ \"valor\": "
                + valor + ", \"tipo\": " + (tipo == null ? null : "\"" + tipo + "\"") + " }] }").andExpect(status().isOk());
    }

    private ResultActions condicao(String quem, String codigo, String corpo) throws Exception {
        return trocar(mesa("/combate/combatentes/" + idDe(quem) + "/condicoes/" + codigo), mestre, corpo).andExpect(status().isOk());
    }

    private void iniciativa(String quem, int valor) throws Exception {
        trocar(mesa("/combate/combatentes/" + idDe(quem)), mestre, "{ \"iniciativa\": " + valor + " }").andExpect(status().isOk());
    }

    private ResultActions proximo() throws Exception {
        return postar(mesa("/combate/proximo-turno"), mestre, "").andExpect(status().isOk());
    }

    // ---------- Iniciativa ----------

    @Test
    void aIniciativaRolaUmDadoPorPontoDeAgilidadeEFicaOMaior() throws Exception {
        comecar();
        dados.proximos(4, 11, 3); // 3 dados: os 2 da Agilidade e o de ajuda
        postar(mesa("/combate/minha-iniciativa"), pedro, "{ \"dadosAMais\": 1 }").andExpect(status().isOk())
                .andExpect(jsonPath("$.combatentes[?(@.meu == true)].iniciativa").value(16)); // 11 + 5 do treino
        buscar("/api/rolagens", pedro).andExpect(jsonPath("$[0].dados", hasSize(3)));

        dados.proximos(2, 9, 8, 17); // Clara: 2d20; Vulto: 2d20
        postar(mesa("/combate/rolar-iniciativa"), mestre, "").andExpect(status().isOk())
                .andExpect(jsonPath("$.combatentes[0].nome").value("Vulto")).andExpect(jsonPath("$.combatentes[0].iniciativa").value(22));
    }

    @Test
    void oSurdoPerdeDadosNaIniciativa() throws Exception {
        comecar();
        condicao("Rui Nogueira", "SURDO", "{}");
        dados.proximos(12, 5); // sem dado nenhum: rola 2 e fica o menor
        postar(mesa("/combate/minha-iniciativa"), pedro, "{}").andExpect(jsonPath("$.combatentes[?(@.meu == true)].iniciativa").value(10));
    }

    // ---------- Dano ----------

    @Test
    void aAmeacaResisteEOAgentePerdePvOuSanidade() throws Exception {
        comecar();
        dano("Vulto", 12, "CORTE").andExpect(jsonPath("$.alvos[0].pv").value(7)).andExpect(jsonPath("$.alvos[0].danos[0].valor").value(12));
        dano("Vulto", 12, "FRIO").andExpect(jsonPath("$.alvos[0].pv").value(0));
        dano("Vulto", 40, null).andExpect(jsonPath("$.alvos[0].aviso").value("Caiu"));

        int pv = ler(buscar(rui, pedro), "$.escolhas.recursos.pv");
        int sanidade = ler(buscar(rui, pedro), "$.escolhas.recursos.sanidade");
        dano("Rui Nogueira", 5, "IMPACTO").andExpect(jsonPath("$.alvos[0].pv").value(5));
        dano("Rui Nogueira", 4, "MENTAL").andExpect(jsonPath("$.alvos[0].sanidade").value(4)).andExpect(jsonPath("$.alvos[0].pv").value(0));
        buscar(rui, pedro).andExpect(jsonPath("$.escolhas.recursos.pv").value(pv - 5))
                .andExpect(jsonPath("$.escolhas.recursos.sanidade").value(sanidade - 4));
        dano("Rui Nogueira", 99, "MENTAL").andExpect(jsonPath("$.alvos[0].aviso").value("Enlouquecendo"));
    }

    @Test
    void aMesaNaoRecebeOsNumerosDaAmeaca() throws Exception {
        comecar();
        dano("Vulto", 12, "CORTE");
        buscar(mesa("/combate"), pedro).andExpect(jsonPath("$.combatentes[?(@.nome == 'Vulto')].pvAtual", contains(nullValue())))
                .andExpect(jsonPath("$.combatentes[?(@.nome == 'Vulto')].classeDeArmadura", contains(nullValue())))
                .andExpect(jsonPath("$.combatentes[?(@.nome == 'Vulto')].temFicha").value(false));
        buscar(mesa("/combate/registro"), pedro).andExpect(jsonPath("$[0].texto").value("Vulto sofreu dano"))
                .andExpect(content().string(not(containsString("PV"))));
        buscar(mesa("/combate/registro"), mestre).andExpect(jsonPath("$[0].texto").value("Vulto sofreu 7 (PV 23)"));
        // Nem o PV e a Sanidade dos outros jogadores
        dano("Rui Nogueira", 3, "MENTAL");
        buscar(mesa("/combate"), bia).andExpect(jsonPath("$.combatentes[?(@.nome == 'Rui Nogueira')].pvAtual", contains(nullValue())));
        buscar(mesa("/combate/registro"), bia).andExpect(jsonPath("$[0].texto").value("Rui Nogueira perdeu Sanidade"));
    }

    // ---------- Turnos, morrendo e desfazer ----------

    @Test
    void osTurnosMorrendoContamSozinhos() throws Exception {
        comecar();
        iniciativa("Rui Nogueira", 20);
        iniciativa("Vulto", 10);
        dano("Rui Nogueira", 99, "IMPACTO").andExpect(jsonPath("$.alvos[0].aviso").value("Morrendo"));
        buscar(mesa("/combate"), bia).andExpect(jsonPath("$.combatentes[0].condicoes", contains("Morrendo")));

        proximo();
        buscar(mesa("/combate/registro"), bia).andExpect(jsonPath("$[0].texto").value("Vez de Rui Nogueira. Morrendo: turno 1 de 3"));
        for (int i = 0; i < 4; i++) {
            proximo();
        }
        buscar(mesa("/combate/registro"), bia).andExpect(jsonPath("$[0].texto").value("Rodada 3. Vez de Rui Nogueira. Morreu"));
        buscar(rui, pedro).andExpect(jsonPath("$.escolhas.recursos.morte.perdido").value(true));

        postar(mesa("/combate/desfazer"), mestre, "").andExpect(status().isOk()).andExpect(jsonPath("$.avisos", hasSize(0)));
        buscar(rui, pedro).andExpect(jsonPath("$.escolhas.recursos.morte.perdido").value(false))
                .andExpect(jsonPath("$.escolhas.recursos.morte.turnos").value(2));
    }

    @Test
    void desfazerVoltaAFichaMasNaoPassaPorCimaDoJogador() throws Exception {
        comecar();
        int pv = ler(buscar(rui, pedro), "$.escolhas.recursos.pv");
        dano("Rui Nogueira", 5, "IMPACTO");
        postar(mesa("/combate/desfazer"), mestre, "").andExpect(jsonPath("$.avisos", hasSize(0)));
        buscar(rui, pedro).andExpect(jsonPath("$.escolhas.recursos.pv").value(pv));

        dano("Rui Nogueira", 5, "IMPACTO");
        postar(rui + "/recursos", pedro, "{ \"acao\": \"CURA\", \"valor\": 1 }").andExpect(status().isOk());
        postar(mesa("/combate/desfazer"), mestre, "").andExpect(jsonPath("$.avisos", hasSize(1)));
        buscar(rui, pedro).andExpect(jsonPath("$.escolhas.recursos.pv").value(pv - 4));
    }

    @Test
    void aCondicaoRepetidaPioraEOPrazoVaiJunto() throws Exception {
        comecar();
        iniciativa("Rui Nogueira", 20);
        condicao("Rui Nogueira", "ABALADO", "{}");
        condicao("Rui Nogueira", "ABALADO", "{ \"rodadas\": 1 }")
                .andExpect(jsonPath("$.combatentes[0].condicoes", contains("Apavorado")))
                .andExpect(jsonPath("$.combatentes[0].rodadasDasCondicoes", contains(1)));
        buscar(mesa("/combate/registro"), bia).andExpect(jsonPath("$[0].texto").value("Rui Nogueira: Apavorado, por 1 rodada"));
        proximo();
        proximo().andExpect(jsonPath("$.combatentes[0].condicoes", hasSize(0)));
        buscar(rui, pedro).andExpect(jsonPath("$.condicoes", hasSize(0)));
        // A do D&D que o OP não tem
        trocar(mesa("/combate/combatentes/" + idDe("Vulto") + "/condicoes/ENFEITICADO"), mestre, "{}")
                .andExpect(status().isUnprocessableContent());
    }

    // ---------- As ações da ameaça ----------

    @Test
    void oCriticoSegueAMargemESoMultiplicaOsDados() throws Exception {
        comecar();
        String acoes = doOp("/combate/combatentes/" + idDe("Vulto") + "/acoes/");
        dados.proximos(3, 19, 5, 6, 7); // 2d20, e 3d8 no crítico
        postar(acoes + "0/rolar", mestre, "{}").andExpect(status().isOk()).andExpect(jsonPath("$.critico").value(true))
                .andExpect(jsonPath("$.teste.total").value(26)).andExpect(jsonPath("$.dano.total").value(20))
                .andExpect(jsonPath("$.dano.expressao").value("3d8+2")).andExpect(jsonPath("$.tipoDeDano").value("CORTE"));
        // Secreta, a não ser que o mestre mostre
        buscar(mesa("/rolagens"), pedro).andExpect(jsonPath("$", hasSize(0)));
        dados.proximos(3, 18, 5);
        postar(acoes + "0/rolar", mestre, "{ \"naVistaDaMesa\": true }").andExpect(jsonPath("$.critico").value(false));
        buscar(mesa("/rolagens"), pedro).andExpect(jsonPath("$", hasSize(2)));

        postar(acoes + "1/rolar", mestre, "{}").andExpect(status().isUnprocessableContent());
        postar(acoes + "9/rolar", mestre, "{}").andExpect(status().isNotFound());
    }

    @Test
    void oSustoTestaAVontadeDeQuemAindaSeAbala() throws Exception {
        comecar();
        String presenca = doOp("/combate/combatentes/" + idDe("Vulto") + "/presenca");
        dados.proximos(3, 18, 2, 4, 5); // Rui: 1d20; Clara: 2d20 com treino; o dano
        postar(presenca, mestre, "{}").andExpect(status().isOk()).andExpect(jsonPath("$.dt").value(15))
                .andExpect(jsonPath("$.grupo[0].passou").value(false)).andExpect(jsonPath("$.grupo[1].passou").value(true))
                .andExpect(jsonPath("$.dano.total").value(9));
        // O mestre aplica depois: rolar não muda ninguém
        buscar(rui, pedro).andExpect(jsonPath("$.condicoes", hasSize(0)));

        banco.update("update personagem_op set ficha = jsonb_set(ficha, '{passo}', '8')");
        postar(presenca, mestre, "{}").andExpect(jsonPath("$.grupo[0].imune").value(true)).andExpect(jsonPath("$.dano").value(nullValue()));
    }

    // ---------- Escudo e recompensas ----------

    @Test
    void oEscudoMostraPvSanidadeEsforcoEDefesa() throws Exception {
        postar(rui + "/recursos", pedro, "{ \"acao\": \"PERDER_SANIDADE\", \"valor\": 2 }").andExpect(status().isOk());
        var ficha = buscar(rui, pedro);
        buscar(doOp("/escudo"), mestre).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].nome").value("Rui Nogueira")).andExpect(jsonPath("$[0].jogador").value("Pedro"))
                .andExpect(jsonPath("$[0].pv").value(CampanhaDoOpApiTest.<Integer>ler(ficha, "$.ficha.maximos.pv")))
                .andExpect(jsonPath("$[0].sanidade").value(CampanhaDoOpApiTest.<Integer>ler(ficha, "$.ficha.maximos.sanidade") - 2))
                .andExpect(jsonPath("$[0].peMaximo").value(CampanhaDoOpApiTest.<Integer>ler(ficha, "$.ficha.maximos.pe")))
                .andExpect(jsonPath("$[0].defesa").value(CampanhaDoOpApiTest.<Integer>ler(ficha, "$.ficha.defesa")))
                .andExpect(jsonPath("$[0].iniciativa.dados").value(2));
        buscar(doOp("/escudo"), pedro).andExpect(status().isForbidden());
    }

    @Test
    void oMestreAbreAFichaEmLeituraEOColegaNao() throws Exception {
        int membro = this.<Integer>membros().getFirst();
        buscar(doOp("/membros/" + membro + "/agente"), mestre).andExpect(status().isOk()).andExpect(jsonPath("$.nome").value("Rui Nogueira"));
        buscar(doOp("/membros/" + membro + "/agente"), bia).andExpect(status().isForbidden());
        buscar(doOp("/membros/99999/agente"), mestre).andExpect(status().isNotFound());
    }

    private <T> List<T> membros() throws Exception {
        return ler(buscar(doOp("/escudo"), mestre), "$[*].membroId");
    }

    @Test
    void oNexDoMestreEsperaAEscolhaDoJogador() throws Exception {
        String todos = membros().toString();
        postar(doOp("/recompensas"), mestre, "{ \"membros\": " + todos + ", \"passos\": 1, \"prestigio\": 20 }").andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nex").value(5)).andExpect(jsonPath("$[0].nexLiberado").value(1)).andExpect(jsonPath("$[0].nexLiberadoAte").value(10)).andExpect(jsonPath("$[1].prestigio").value(20));
        buscar(rui, pedro).andExpect(jsonPath("$.escolhas.nexLiberado").value(1)).andExpect(jsonPath("$.nexLiberadoAte").value(10));

        String trilha = ler(buscar("/api/op/catalogo", pedro), "$.trilhas[?(@.classe == 'COMBATENTE')].codigo").toString();
        String primeira = trilha.replaceAll("^\\[\"([^\"]+)\".*", "$1");
        postar(rui + "/nex", pedro, "{ \"trilha\": \"" + primeira + "\" }").andExpect(status().isOk())
                .andExpect(jsonPath("$.ficha.nex").value(10)).andExpect(jsonPath("$.nexLiberadoAte").doesNotExist()).andExpect(jsonPath("$.escolhas.nexLiberado").value(0));
        apagar(rui + "/nex", pedro).andExpect(jsonPath("$.ficha.nex").value(5)).andExpect(jsonPath("$.escolhas.nexLiberado").value(1)).andExpect(jsonPath("$.nexLiberadoAte").value(10));

        postar(doOp("/recompensas"), pedro, "{ \"membros\": " + todos + ", \"passos\": 1 }").andExpect(status().isForbidden());
        postar(doOp("/recompensas"), mestre, "{ \"membros\": " + todos + " }").andExpect(status().isUnprocessableContent());
        postar(doOp("/recompensas"), mestre, "{ \"membros\": [99999], \"passos\": 1 }").andExpect(status().isUnprocessableContent());
    }

    @Test
    void aFichaGuardadaAntesDoNexLiberadoContinuaAbrindo() throws Exception {
        banco.update("update personagem_op set ficha = ficha - 'nexLiberado'");
        buscar(rui, pedro).andExpect(status().isOk()).andExpect(jsonPath("$.escolhas.nexLiberado").value(0));
    }

    // ---------- Ameaças, encontros e mapa ----------

    @Test
    void oEncontroUsaAsAmeacasDoMestre() throws Exception {
        buscar(doOp("/ameacas"), mestre).andExpect(jsonPath("$[*].nome", contains("Vulto")));
        buscar(doOp("/ameacas"), pedro).andExpect(status().isForbidden());

        int encontro = ler(postar(mesa("/encontros"), mestre, "{ \"nome\": \"No porão\", \"criaturas\": [{ \"monstroId\": " + vulto
                + ", \"quantidade\": 2 }] }").andExpect(status().isCreated()).andExpect(jsonPath("$.criaturas[0].nd").value("20"))
                .andExpect(jsonPath("$.avaliacao").value(nullValue())), "$.id");
        postar(mesa("/encontros"), mestre, "{ \"nome\": \"Errado\", \"criaturas\": [{ \"codigo\": \"goblin\", \"quantidade\": 1 }] }")
                .andExpect(status().isNotFound());
        postar(mesa("/combate"), mestre, "{ \"encontroId\": " + encontro + " }").andExpect(status().isCreated())
                .andExpect(jsonPath("$.combatentes[*].nome", contains("Vulto 1", "Vulto 2")));
        // Apagar a ameaça não tira a ficha de quem já está no combate
        apagar("/api/conteudos/" + vulto, mestre).andExpect(status().isNoContent());
        buscar(doOp("/combate/combatentes/" + idDe("Vulto 1") + "/ameaca"), mestre).andExpect(jsonPath("$.pv").value(30));
        buscar(doOp("/combate/combatentes/" + idDe("Vulto 1") + "/ameaca"), pedro).andExpect(status().isForbidden());
        postar(mesa("/mapa/fichas"), mestre, "{ \"combatenteId\": " + idDe("Vulto 1") + " }").andExpect(status().is2xxSuccessful());
        assertThat(banco.queryForObject("select tamanho from mapa_ficha", Integer.class)).isEqualTo(2);
    }

    @Test
    void oQueEDeUmSistemaNaoExisteNoOutro() throws Exception {
        for (String url : List.of("/escudo", "/monstros", "/lojas", "/bau", "/tesouros")) {
            buscar(mesa(url), mestre).andExpect(status().isNotFound());
        }
        int doDnd = ler(postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina\" }"), "$.id");
        for (String url : List.of("/escudo", "/ameacas")) {
            buscar("/api/op/campanhas/" + doDnd + url, mestre).andExpect(status().isNotFound());
        }
    }

    // ---------- Ferramentas ----------

    @Test
    void asFerramentasTemTabelasEGeradoresProprios() throws Exception {
        buscar("/api/op/ferramentas/tabelas", mestre).andExpect(jsonPath("$[1].linhas", hasSize(20)))
                .andExpect(jsonPath("$[1].linhas[19][0]").value("99%"))
                .andExpect(jsonPath("$[0].linhas[?(@[0]=='Vulnerável')][1]", contains("O personagem sofre –2 na Defesa.")))
                .andExpect(jsonPath("$[0].linhas[?(@[0]=='Surpreendido')][1]", contains("Desprevenido e sem agir.")));
        for (GeradoresDoOp.Tipo tipo : GeradoresDoOp.Tipo.values()) {
            buscar("/api/op/ferramentas/geradores/" + tipo + "?quantidade=10", mestre).andExpect(jsonPath("$", hasSize(10)));
        }
    }
}
