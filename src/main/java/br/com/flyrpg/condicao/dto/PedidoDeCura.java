package br.com.flyrpg.condicao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PositiveOrZero;

/** Serve pra cura e pra ganhar ou perder PV temporários. */
public record PedidoDeCura(@PositiveOrZero(message = "O valor não pode ser negativo") @Schema(example = "5") int valor) {
}
