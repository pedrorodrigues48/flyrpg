package br.com.flyrpg.combate;

import java.util.List;
import java.util.Map;

/** Como o combate estava antes de uma ação. Guardado em JSON junto da linha do registro. */
public record RetratoDoCombate(int rodada, Long turnoAtualId, List<DoCombatente> combatentes, List<DoPersonagem> personagens) {

    public record DoCombatente(long id, Integer iniciativa, int pvAtual, String condicoes, String concentracao,
                               Map<String, Integer> duracoes, boolean fora) {
    }

    /**
     * Só os personagens que a ação mudou. O que vai dentro de cada retrato é do sistema dele.
     *
     * @param depois como ficou: se o jogador já mexeu na ficha de novo, desfazer não passa por cima
     */
    public record DoPersonagem(long id, String nome, Map<String, Object> antes, Map<String, Object> depois) {
    }
}
