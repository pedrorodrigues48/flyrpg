package br.com.flyrpg.diario.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record PedidoDeAnotacao(
        @NotBlank(message = "Dê um título à anotação")
        @Size(max = 120, message = "O título pode ter até 120 caracteres")
        String titulo,

        @Size(max = 20_000, message = "O texto pode ter até 20 mil caracteres")
        String texto) {

    public PedidoDeAnotacao {
        titulo = titulo == null ? null : titulo.strip();
        texto = texto == null ? "" : texto;
    }
}
