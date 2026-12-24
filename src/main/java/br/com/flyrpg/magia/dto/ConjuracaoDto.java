package br.com.flyrpg.magia.dto;

import br.com.flyrpg.personagem.dto.Referencia;

/**
 * @param circuloGasto          0 quando não gastou espaço (truque ou ritual)
 * @param concentracaoEncerrada a magia que caiu porque começou outra de concentração, ou null
 * @param rolada                o que caiu nos dados; null se a magia não rola nada agora
 */
public record ConjuracaoDto(MagiasDto magias, int circuloGasto, Referencia concentracaoEncerrada,
                            MagiaRoladaDto rolada) {
}
