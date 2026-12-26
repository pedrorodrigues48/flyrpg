package br.com.flyrpg.conteudo.dto;

import java.util.List;

/** @param jaTinha os nomes que a pessoa já tinha neste tipo: ficaram como estavam */
public record ImportacaoDto(List<ConteudoDto> criados, List<String> jaTinha) {
}
