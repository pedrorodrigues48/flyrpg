package br.com.flyrpg.conteudo.dto;

import br.com.flyrpg.conteudo.Situacao;

/** O que alguém liberou, ou pediu para liberar, na campanha. Só o mestre recebe. */
public record ConteudoDaCampanhaDto(ConteudoDto conteudo, String dono, Situacao situacao) {
}
