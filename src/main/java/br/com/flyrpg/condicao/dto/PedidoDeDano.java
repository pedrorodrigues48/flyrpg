package br.com.flyrpg.condicao.dto;

import jakarta.validation.constraints.PositiveOrZero;

/** @param critico dano de acerto crítico: a 0 PV, conta duas falhas no teste contra a morte */
public record PedidoDeDano(@PositiveOrZero(message = "O dano não pode ser negativo") int valor, boolean critico) {
}
