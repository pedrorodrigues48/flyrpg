package br.com.flyrpg.combate;

import br.com.flyrpg.condicao.RetratoDoEstado;
import br.com.flyrpg.regras.dnd5e.Condicao;
import java.util.List;
import java.util.Map;

/** Como o combate estava antes de uma ação. Guardado em JSON junto da linha do registro. */
public record RetratoDoCombate(int rodada, Long turnoAtualId, List<DoCombatente> combatentes, List<DoPersonagem> personagens) {

    public record DoCombatente(long id, Integer iniciativa, int pvAtual, String condicoes, String concentracao,
                               Map<Condicao, Integer> duracoes, boolean fora) {
    }

    /**
     * Só os personagens que a ação mudou.
     *
     * @param depois como ficou: se o jogador já mexeu na ficha de novo, desfazer não passa por cima
     */
    public record DoPersonagem(long id, String nome, RetratoDoEstado antes, RetratoDoEstado depois) {
    }
}
