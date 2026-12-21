package br.com.flyrpg.chat.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PedidoDeMensagem(
        @NotBlank(message = "Escreva a mensagem")
        @Size(max = 1000, message = "A mensagem pode ter até 1000 caracteres")
        @Schema(example = "Chego com 10 minutos de atraso!")
        String texto) {

    public PedidoDeMensagem {
        texto = texto == null ? null : texto.strip();
    }
}
