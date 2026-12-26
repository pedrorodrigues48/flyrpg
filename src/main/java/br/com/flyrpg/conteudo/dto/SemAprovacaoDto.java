package br.com.flyrpg.conteudo.dto;

import br.com.flyrpg.conteudo.TipoDeConteudo;

/** @param pendente se o dono já pediu para liberar e falta o mestre responder */
public record SemAprovacaoDto(TipoDeConteudo tipo, String nome, boolean pendente) {
}
