package br.com.flyrpg.diario.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PedidoDeAnotacao(
        @NotBlank(message = "Dê um título à anotação")
        @Size(max = 120, message = "O título pode ter até 120 caracteres")
        @Schema(example = "Sessão 1")
        String titulo,

        @Size(max = 20_000, message = "O texto pode ter até 20 mil caracteres")
        @Schema(example = "Chegamos em Pedravila. O ferreiro esconde alguma coisa.")
        String texto) {

    public PedidoDeAnotacao {
        titulo = titulo == null ? null : titulo.strip();
        texto = texto == null ? "" : texto;
    }
}
