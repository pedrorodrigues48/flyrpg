package br.com.flyrpg.handout.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PedidoDeHandout(
        @NotBlank(message = "Dê um título ao handout")
        @Size(max = 120, message = "O título pode ter até 120 caracteres")
        @Schema(example = "Carta do ferreiro")
        String titulo,

        @Size(max = 10_000, message = "O texto pode ter até 10 mil caracteres")
        String texto) {

    public PedidoDeHandout {
        titulo = titulo == null ? null : titulo.strip();
        texto = texto == null ? "" : texto;
    }
}
