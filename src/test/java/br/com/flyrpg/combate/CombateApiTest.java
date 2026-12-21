package br.com.flyrpg.combate;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.flyrpg.ApiTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** O rastreador de iniciativa. */
class CombateApiTest extends ApiTest {

    private String mestre;
    private String pedro;
    private String url;
    private long goblins;

    @BeforeEach
    void montarAMesa() throws Exception {
        mestre = novoJogador("Ana");
        pedro = novoJogador("Pedro");
        var criada = postar("/api/campanhas", mestre, "{ \"nome\": \"A Mina Perdida\" }");
        String campanha = "/api/campanhas/" + ler(criada, "$.id");
        url = campanha + "/combate";
        long thorin = criarPersonagem(pedro, THORIN);
        postar("/api/convites/" + ler(criada, "$.codigoDeConvite"), pedro, "{ \"personagemId\": " + thorin + " }")
                .andExpect(status().isOk());
        goblins = ((Integer) ler(postar(campanha + "/encontros", mestre,
                "{ \"nome\": \"Emboscada\", \"criaturas\": [{ \"codigo\": \"goblin\", \"quantidade\": 2 }] }"), "$.id"))
                .longValue();
    }

    private void comecar() throws Exception {
        postar(url, mestre, "{ \"encontroId\": " + goblins + ", \"incluirGrupo\": true }")
                .andExpect(status().isCreated());
    }

    @Test
    void semCombateAMesaRecebeAtivoFalso() throws Exception {
        buscar(url, pedro).andExpect(jsonPath("$.ativo").value(false));
    }

    @Test
    void comecaComOsMonstrosDoEncontroEOGrupo() throws Exception {
        comecar();

        buscar(url, mestre)
                .andExpect(jsonPath("$.ativo").value(true))
                .andExpect(jsonPath("$.rodada").value(1))
                .andExpect(jsonPath("$.combatentes.length()").value(3))
                .andExpect(jsonPath("$.combatentes[0].nome").value("Goblin 1"))
                .andExpect(jsonPath("$.combatentes[1].nome").value("Goblin 2"))
                .andExpect(jsonPath("$.combatentes[2].nome").value("Thorin"))
                .andExpect(jsonPath("$.combatentes[0].pvAtual").value(7))
                .andExpect(jsonPath("$.combatentes[0].classeDeArmadura").value(15));
    }

    @Test
    void rolaAIniciativaESegueATurnoERodada() throws Exception {
        comecar();
        dados.proximos(10, 5, 12); // Goblin 1: 12 (10+2), Goblin 2: 7 (5+2), Thorin: 12 (12+0)
        postar(url + "/rolar-iniciativa", mestre, "").andExpect(status().isOk())
                .andExpect(jsonPath("$.combatentes[0].nome").value("Goblin 1"))
                .andExpect(jsonPath("$.combatentes[1].nome").value("Thorin"))
                .andExpect(jsonPath("$.combatentes[2].nome").value("Goblin 2"))
                .andExpect(jsonPath("$.combatentes[2].iniciativa").value(7));

        long primeiro = ((Integer) ler(buscar(url, mestre), "$.combatentes[0].id")).longValue();
        postar(url + "/proximo-turno", mestre, "").andExpect(jsonPath("$.turnoAtualId").value(primeiro))
                .andExpect(jsonPath("$.rodada").value(1));
        postar(url + "/proximo-turno", mestre, "");
        postar(url + "/proximo-turno", mestre, "");
        postar(url + "/proximo-turno", mestre, "").andExpect(jsonPath("$.turnoAtualId").value(primeiro))
                .andExpect(jsonPath("$.rodada").value(2));
    }

    @Test
    void oJogadorVeAFaixaDoMonstroMasNaoOsNumeros() throws Exception {
        comecar();
        long goblin = ((Integer) ler(buscar(url, mestre), "$.combatentes[0].id")).longValue();
        trocar(url + "/combatentes/" + goblin, mestre, "{ \"pvAtual\": 3, \"condicoes\": [\"ENVENENADO\"] }")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.combatentes[0].pvAtual").value(3));

        buscar(url, pedro)
                .andExpect(jsonPath("$.combatentes[0].faixa").value("BAIXO"))
                .andExpect(jsonPath("$.combatentes[0].pvAtual").doesNotExist())
                .andExpect(jsonPath("$.combatentes[0].classeDeArmadura").doesNotExist())
                .andExpect(jsonPath("$.combatentes[0].condicoes[0]").value("Envenenado"))
                // o próprio personagem ele vê com números
                .andExpect(jsonPath("$.combatentes[2].pvAtual").value(14));
    }

    @Test
    void monstroAZeroPvSaiDaOrdemDeTurnos() throws Exception {
        comecar();
        dados.proximos(10, 5, 12);
        postar(url + "/rolar-iniciativa", mestre, "");
        long goblin1 = ((Integer) ler(buscar(url, mestre), "$.combatentes[0].id")).longValue();
        trocar(url + "/combatentes/" + goblin1, mestre, "{ \"pvAtual\": 0 }");

        postar(url + "/proximo-turno", mestre, "").andExpect(jsonPath("$.combatentes[0].faixa").value("MORTO"));
        // A vez vai para Thorin, que vem depois do Goblin 1 morto
        long thorin = ((Integer) ler(buscar(url, mestre), "$.combatentes[1].id")).longValue();
        buscar(url, mestre).andExpect(jsonPath("$.turnoAtualId").value(thorin));
    }

    @Test
    void tirarAdicionarEEncerrar() throws Exception {
        comecar();
        postar(url + "/monstros", mestre, "{ \"codigo\": \"lobo\", \"quantidade\": 1 }")
                .andExpect(jsonPath("$.combatentes.length()").value(4));
        long goblin = ((Integer) ler(buscar(url, mestre), "$.combatentes[0].id")).longValue();
        apagar(url + "/combatentes/" + goblin, mestre).andExpect(jsonPath("$.combatentes.length()").value(3));

        postar(url, mestre, "{}").andExpect(status().isUnprocessableEntity()); // já existe um
        apagar(url, mestre).andExpect(status().isNoContent());
        buscar(url, mestre).andExpect(jsonPath("$.ativo").value(false));
    }

    @Test
    void jogadorNaoConduz() throws Exception {
        comecar();
        postar(url + "/proximo-turno", pedro, "").andExpect(status().isForbidden());
        postar(url + "/rolar-iniciativa", pedro, "").andExpect(status().isForbidden());
        trocar(url + "/combatentes/1", pedro, "{ \"pvAtual\": 0 }").andExpect(status().isForbidden());
        apagar(url, pedro).andExpect(status().isForbidden());
        postar(url + "/monstros", pedro, "{ \"codigo\": \"lobo\", \"quantidade\": 1 }").andExpect(status().isForbidden());
    }

    @Test
    void recusaCondicaoInventada() throws Exception {
        comecar();
        long goblin = ((Integer) ler(buscar(url, mestre), "$.combatentes[0].id")).longValue();
        trocar(url + "/combatentes/" + goblin, mestre, "{ \"condicoes\": [\"VOANDO\"] }")
                .andExpect(status().isUnprocessableEntity());
    }
}
