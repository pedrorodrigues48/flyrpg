package br.com.flyrpg.condicao.dto;

import jakarta.validation.constraints.PositiveOrZero;

/** Serve pra cura e pra PV temporários. */
public record PedidoDeCura(@PositiveOrZero(message = "O valor não pode ser negativo") int valor) {
}
