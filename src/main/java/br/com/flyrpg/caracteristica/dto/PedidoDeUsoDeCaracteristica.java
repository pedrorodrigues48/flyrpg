package br.com.flyrpg.caracteristica.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/** @param quantidade mais de 1 só nos pontos (ki, feitiçaria, cura pelas mãos) */
public record PedidoDeUsoDeCaracteristica(
        @NotBlank(message = "Diga a característica") @Schema(example = "barbaro/furia") String chave,
        @Schema(example = "1") Integer quantidade) {

    public PedidoDeUsoDeCaracteristica {
        quantidade = quantidade == null ? 1 : quantidade;
    }
}
