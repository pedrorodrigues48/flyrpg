package br.com.flyrpg.condicao;

import br.com.flyrpg.regras.dnd5e.Condicao;
import br.com.flyrpg.regras.dnd5e.PontosDeVida;
import java.util.Set;

/**
 * Como um personagem estava num momento do combate, para poder desfazer.
 *
 * @param concentrandoEm o código da magia, ou null
 * @param ativas         as características ligadas (a Fúria, por exemplo), que caem junto com o personagem
 */
public record RetratoDoEstado(PontosDeVida pv, Set<Condicao> condicoes, int exaustao, String concentrandoEm,
                              Set<String> ativas) {
}
