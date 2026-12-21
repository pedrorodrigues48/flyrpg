package br.com.flyrpg.magia.dto;

/**
 * @param circuloGasto        0 quando não gastou espaço (truque ou ritual)
 * @param concentracaoEncerrada a magia que caiu porque começou outra de concentração, ou null
 */
public record ConjuracaoDto(MagiasDto magias, int circuloGasto, MagiasDto.MagiaDto concentracaoEncerrada) {
}
