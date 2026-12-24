package br.com.flyrpg.ataque.dto;

import br.com.flyrpg.dados.dto.RolagemDto;
import br.com.flyrpg.regras.dnd5e.TipoDeDano;

/**
 * O que caiu nos dados.
 *
 * @param dano      null quando errou com 1 natural, a arma não causa dano ou o dano é fixo
 * @param danoTotal nunca é negativo; null quando não há dano
 */
public record AtaqueRoladoDto(String nome, RolagemDto ataque, RolagemDto dano, Integer danoTotal,
                              TipoDeDano tipoDeDano, boolean critico) {
}
