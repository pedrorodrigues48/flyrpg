package br.com.flyrpg.sessao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

/**
 * @param agendadaPara quando a sessão acontece; pode ficar em branco enquanto o grupo combina
 * @param resumo       o que aconteceu: todos da campanha leem
 * @param notasDoMestre só o mestre lê
 */
public record PedidoDeSessao(
        @NotBlank(message = "Dê um título à sessão")
        @Size(max = 120, message = "O título pode ter até 120 caracteres")
        @Schema(example = "Sessão 1: A estrada para Pedravila")
        String titulo,

        @Schema(example = "2026-12-28T22:00:00Z")
        Instant agendadaPara,

        @Size(max = 20_000, message = "O resumo pode ter até 20 mil caracteres")
        String resumo,

        @Size(max = 20_000, message = "As notas podem ter até 20 mil caracteres")
        String notasDoMestre) {

    public PedidoDeSessao {
        titulo = titulo == null ? null : titulo.strip();
        resumo = resumo == null ? "" : resumo;
        notasDoMestre = notasDoMestre == null ? "" : notasDoMestre;
    }
}
