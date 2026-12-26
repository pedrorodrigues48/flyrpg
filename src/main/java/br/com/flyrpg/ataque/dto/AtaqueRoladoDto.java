package br.com.flyrpg.ataque.dto;

import br.com.flyrpg.dados.dto.RolagemDto;
import br.com.flyrpg.regras.dnd5e.TipoDeDano;
import java.util.List;

/**
 * O que caiu nos dados.
 *
 * @param dano      null quando errou com 1 natural, a arma não causa dano ou o dano é fixo
 * @param danoTotal só o da arma; nunca é negativo; null quando não há dano
 * @param extras    os danos a mais, cada um com o próprio tipo
 * @param soma      tudo junto; null quando não há dano
 */
public record AtaqueRoladoDto(String nome, RolagemDto ataque, RolagemDto dano, Integer danoTotal,
                              TipoDeDano tipoDeDano, boolean critico, List<ExtraRoladoDto> extras, Integer soma) {

    public record ExtraRoladoDto(String nome, RolagemDto rolagem, int total, TipoDeDano tipo) {
    }
}
