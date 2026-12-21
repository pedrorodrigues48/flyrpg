package br.com.flyrpg.condicao.dto;

import br.com.flyrpg.dados.dto.RolagemDto;

/**
 * @param salvaguardaDeConcentracao a rolagem de CON, se estava mantendo uma magia (senão, null)
 * @param concentracaoEncerrada     a magia que caiu com o dano, ou null
 */
public record DanoDto(EstadoDto estado, RolagemDto salvaguardaDeConcentracao, String concentracaoEncerrada) {
}
