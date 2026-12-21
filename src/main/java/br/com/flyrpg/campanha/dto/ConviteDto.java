package br.com.flyrpg.campanha.dto;

import br.com.flyrpg.regras.Sistema;

/** O que se vê de um convite antes de aceitar. */
public record ConviteDto(Long campanhaId, String nome, String mestre, Sistema sistema, boolean jaParticipo) {
}
