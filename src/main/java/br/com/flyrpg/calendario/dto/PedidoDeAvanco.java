package br.com.flyrpg.calendario.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** @param dias quantos dias passam; negativo volta */
public record PedidoDeAvanco(@Min(-100_000) @Max(100_000) int dias) {
}
