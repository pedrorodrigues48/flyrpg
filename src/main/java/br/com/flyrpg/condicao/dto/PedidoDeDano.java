package br.com.flyrpg.condicao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PositiveOrZero;

/** @param critico dano de acerto crítico: a 0 PV, conta duas falhas no teste contra a morte */
public record PedidoDeDano(@PositiveOrZero(message = "O dano não pode ser negativo") @Schema(example = "5") int valor,
                           @Schema(example = "false") boolean critico) {
}
