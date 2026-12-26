package br.com.flyrpg.combate;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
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

/** Iniciativa do jogador, condições com prazo, concentração, registro e desfazer. */
class RegistroDoCombateApiTest extends ApiTest {

    private String mestre;
    private String pedro;
    private String combate;
    private String elara;

    @BeforeEach
    void montarOCombate() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"Mina\" }");
        combate = "/api/campanhas/" + ler(criada, "$.id") + "/combate";
        long id = criarPersonagem(pedro, ELARA);
        elara = "/api/personagens/" + id;
        postar("/api/convites/" + ler(criada, "$.codigoDeConvite"), pedro, "{ \"personagemId\": " + id + " }").andExpect(status().isOk());
        postar(combate, mestre, "{ \"incluirGrupo\": true }").andExpect(status().isCreated());
        postar(combate + "/monstros", mestre, "{ \"codigo\": \"goblin\", \"quantidade\": 1 }").andExpect(status().isOk());
    }

    private long idDe(String nome) throws Exception {
        List<Integer> ids = ler(buscar(combate, mestre), "$.combatentes[?(@.nome == '" + nome + "')].id");
        return ids.getFirst();
    }

    private ResultActions condicao(String quem, String codigo, String corpo) throws Exception {
        return trocar(combate + "/combatentes/" + idDe(quem) + "/condicoes/" + codigo, mestre, corpo);
    }

    private ResultActions dano(String quem, int valor) throws Exception {
        return postar(combate + "/dano", mestre,
                "{ \"alvos\": [{ \"combatenteId\": " + idDe(quem) + " }], \"danos\": [{ \"valor\": " + valor + " }] }").andExpect(status().isOk());
    }

    private ResultActions desfazer() throws Exception {
        return postar(combate + "/desfazer", mestre, "");
    }

    private void iniciativas(int daElara, int doGoblin) throws Exception {
        trocar(combate + "/combatentes/" + idDe("Elara"), mestre, "{ \"iniciativa\": " + daElara + " }").andExpect(status().isOk());
        trocar(combate + "/combatentes/" + idDe("Goblin"), mestre, "{ \"iniciativa\": " + doGoblin + " }").andExpect(status().isOk());
    }

    @Test
    void oJogadorRolaAPropriaIniciativaUmaVez() throws Exception {
        buscar(combate, pedro).andExpect(jsonPath("$.combatentes[0].meu").value(true)).andExpect(jsonPath("$.combatentes[1].meu").value(false));
        dados.proximos(11);
        postar(combate + "/minha-iniciativa", pedro, "{}").andExpect(status().isOk())
                .andExpect(jsonPath("$.combatentes[0].iniciativa").value(14)); // 11 + 3 de Destreza
        buscar("/api/rolagens", pedro).andExpect(jsonPath("$[0].descricao").value("Iniciativa"));

        postar(combate + "/minha-iniciativa", pedro, "{}").andExpect(status().isUnprocessableContent());
        postar(combate + "/minha-iniciativa", mestre, "{}").andExpect(status().isNotFound());
        postar(combate + "/minha-iniciativa", novoJogador("Bia"), "{}").andExpect(status().isForbidden());
        // O mestre rola só para quem falta
        dados.proximos(5);
        postar(combate + "/rolar-iniciativa", mestre, "").andExpect(jsonPath("$.combatentes[0].iniciativa").value(14));
    }

    @Test
    void asCondicoesPesamNaIniciativa() throws Exception {
        condicao("Elara", "ENVENENADO", "{}");
        dados.proximos(15, 4); // desvantagem: fica o menor
        postar(combate + "/minha-iniciativa", pedro, "{}").andExpect(jsonPath("$.combatentes[?(@.nome == 'Elara')].iniciativa").value(7));
    }

    @Test
    void aCondicaoComPrazoAcabaNoFimDoTurnoDeQuemTem() throws Exception {
        iniciativas(20, 10);
        condicao("Elara", "ENVENENADO", "{ \"rodadas\": 2 }").andExpect(status().isOk())
                .andExpect(jsonPath("$.combatentes[0].rodadasDasCondicoes[0]").value(2));
        condicao("Goblin", "CEGO", "{ \"rodadas\": 1 }");
        condicao("Goblin", "CAIDO", "{}");
        buscar(elara + "/estado", pedro).andExpect(jsonPath("$.condicoes[0].codigo").value("ENVENENADO"));

        postar(combate + "/proximo-turno", mestre, ""); // vez da Elara
        postar(combate + "/proximo-turno", mestre, "") // acabou o dela
                .andExpect(jsonPath("$.combatentes[0].rodadasDasCondicoes[0]").value(1))
                .andExpect(jsonPath("$.combatentes[1].condicoes", hasSize(2)));
        postar(combate + "/proximo-turno", mestre, "") // acabou o do goblin
                .andExpect(jsonPath("$.combatentes[1].condicoes", contains("Caído")))
                .andExpect(jsonPath("$.combatentes[1].rodadasDasCondicoes[0]").value(nullValue()));
        postar(combate + "/proximo-turno", mestre, "").andExpect(jsonPath("$.combatentes[0].condicoes", hasSize(0)));
        buscar(elara + "/estado", pedro).andExpect(jsonPath("$.condicoes", hasSize(0)));
        buscar(combate + "/registro", pedro).andExpect(jsonPath("$[0].texto").value("Elara: Envenenado acabou. Vez de Goblin"))
                .andExpect(jsonPath("$[1].texto").value("Goblin: Cego acabou. Rodada 2. Vez de Elara"));
    }

    @Test
    void oPrazoNaoAcordaQuemEstaAZeroPv() throws Exception {
        iniciativas(20, 10);
        condicao("Elara", "INCONSCIENTE", "{ \"rodadas\": 1 }");
        dano("Elara", 7);
        postar(combate + "/proximo-turno", mestre, "");
        postar(combate + "/proximo-turno", mestre, "");
        buscar(elara + "/estado", pedro).andExpect(jsonPath("$.condicoes[*].codigo", hasItem("INCONSCIENTE")));
    }

    @Test
    void oJogadorLeORegistroSemOsNumerosDoMonstro() throws Exception {
        dano("Goblin", 4);
        trocar(combate + "/combatentes/" + idDe("Goblin"), mestre, "{ \"concentracao\": \"Teia\" }")
                .andExpect(jsonPath("$.combatentes[?(@.nome == 'Goblin')].concentracao").value("Teia"));

        buscar(combate + "/registro", mestre).andExpect(jsonPath("$[0].texto").value("Goblin: concentrando em Teia"))
                .andExpect(jsonPath("$[0].secreta").value(true)).andExpect(jsonPath("$[0].desfazivel").value(true))
                .andExpect(jsonPath("$[1].texto").value("Goblin sofreu 4 (PV 3)"));
        buscar(combate + "/registro", pedro).andExpect(jsonPath("$[0].texto").value("Goblin sofreu dano"))
                .andExpect(content().string(not(containsString("Teia")))).andExpect(content().string(not(containsString("PV"))));
        buscar(combate, pedro).andExpect(content().string(not(containsString("Teia"))));
        buscar(combate + "/registro", novoJogador("Bia")).andExpect(status().isForbidden());

        apagar(combate, mestre);
        buscar(combate + "/registro", pedro).andExpect(jsonPath("$[0].texto").value("O combate acabou"));
    }

    @Test
    void oDanoAvisaDaConcentracaoDoMonstro() throws Exception {
        trocar(combate + "/combatentes/" + idDe("Goblin"), mestre, "{ \"concentracao\": \"Teia\" }");
        dano("Goblin", 3).andExpect(jsonPath("$.alvos[0].concentracaoDoMonstro.magia").value("Teia"))
                .andExpect(jsonPath("$.alvos[0].concentracaoDoMonstro.cd").value(10));
        dano("Goblin", 50).andExpect(jsonPath("$.alvos[0].concentracaoDoMonstro").value(nullValue()))
                .andExpect(jsonPath("$.alvos[0].concentracaoEncerrada").value("Teia"));
    }

    @Test
    void desfazerVoltaUmPassoDeCadaVez() throws Exception {
        iniciativas(20, 10);
        postar(combate + "/proximo-turno", mestre, "");
        dano("Goblin", 5);
        condicao("Goblin", "CEGO", "{ \"rodadas\": 3 }");
        dano("Elara", 7); // cai inconsciente
        buscar(elara + "/estado", pedro).andExpect(jsonPath("$.pv.atual").value(0));

        desfazer().andExpect(status().isOk()).andExpect(jsonPath("$.texto").value("Elara sofreu 7 (PV 0)"))
                .andExpect(jsonPath("$.avisos", hasSize(0)));
        buscar(elara + "/estado", pedro).andExpect(jsonPath("$.pv.atual").value(7)).andExpect(jsonPath("$.condicoes", hasSize(0)));
        desfazer().andExpect(jsonPath("$.combate.combatentes[1].condicoes", hasSize(0)));
        desfazer().andExpect(jsonPath("$.combate.combatentes[1].pvAtual").value(7));
        desfazer().andExpect(jsonPath("$.combate.turnoAtualId").value(nullValue()));
        buscar(combate + "/registro", pedro).andExpect(jsonPath("$[0].texto").value("Goblin: iniciativa 10"));
    }

    @Test
    void desfazerTrazDeVoltaQuemSaiuETiraQuemEntrou() throws Exception {
        long goblin = idDe("Goblin");
        apagar(combate + "/combatentes/" + goblin, mestre).andExpect(jsonPath("$.combatentes", hasSize(1)));
        desfazer().andExpect(jsonPath("$.combate.combatentes[1].id").value(goblin));

        postar(combate + "/monstros", mestre, "{ \"codigo\": \"lobo\", \"quantidade\": 2 }");
        desfazer().andExpect(jsonPath("$.combate.combatentes", hasSize(2)));
        desfazer(); // a entrada do goblin
        desfazer().andExpect(status().isUnprocessableContent()); // o começo do combate não se desfaz
    }

    @Test
    void desfazerNaoPassaPorCimaDoQueOJogadorFezDepois() throws Exception {
        dano("Elara", 4);
        postar(elara + "/estado/cura", pedro, "{ \"valor\": 1 }").andExpect(status().isOk());
        desfazer().andExpect(jsonPath("$.avisos[0]", containsString("Elara mudou a ficha depois disso")));
        buscar(elara + "/estado", pedro).andExpect(jsonPath("$.pv.atual").value(4));
    }

    @Test
    void desfazerDevolveAConcentracaoQueODanoDerrubou() throws Exception {
        postar(elara + "/estado/dano", pedro, "{ \"valor\": 0 }");
        banco.update("update personagem_dnd5e set concentrando_em = 'sono' where personagem_id = (select id from personagem where nome = 'Elara')");
        dados.proximos(1); // falha na salvaguarda
        dano("Elara", 2).andExpect(jsonPath("$.alvos[0].concentracaoEncerrada").exists());
        desfazer();
        buscar(combate, pedro).andExpect(jsonPath("$.combatentes[0].concentracao").exists());
    }

    @Test
    void oJogadorNaoConduz() throws Exception {
        long goblin = idDe("Goblin");
        postar(combate + "/desfazer", pedro, "").andExpect(status().isForbidden());
        trocar(combate + "/combatentes/" + goblin + "/condicoes/CEGO", pedro, "{}").andExpect(status().isForbidden());
        apagar(combate + "/combatentes/" + goblin + "/condicoes/CEGO", pedro).andExpect(status().isForbidden());
        condicao("Goblin", "TONTO", "{}").andExpect(status().isUnprocessableContent());
        condicao("Goblin", "CEGO", "{ \"rodadas\": 0 }").andExpect(status().isBadRequest());
    }
}
