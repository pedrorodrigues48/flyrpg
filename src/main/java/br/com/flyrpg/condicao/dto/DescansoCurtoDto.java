package br.com.flyrpg.condicao.dto;

import java.util.List;

/** @param rolagens o que cada dado de vida curou (o dado + CON, nunca menos que 0) */
public record DescansoCurtoDto(EstadoDto estado, List<Integer> rolagens, int pvRecuperados) {
}
