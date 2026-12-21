package br.com.flyrpg.chat.dto;

import java.time.Instant;

/** @param souEu a mensagem é de quem está olhando */
public record MensagemDto(long id, String quem, boolean souEu, String texto, Instant criadoEm) {
}
