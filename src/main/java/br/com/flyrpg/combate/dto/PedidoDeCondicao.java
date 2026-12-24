package br.com.flyrpg.combate.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** @param rodadas quantos turnos de quem tem a condição ela dura; null para durar até alguém tirar */
public record PedidoDeCondicao(@Min(value = 1, message = "A duração vai de 1 a 100 rodadas")
                               @Max(value = 100, message = "A duração vai de 1 a 100 rodadas") Integer rodadas) {
}
