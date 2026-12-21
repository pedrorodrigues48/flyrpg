package br.com.flyrpg.condicao.dto;

import jakarta.validation.constraints.PositiveOrZero;

/** @param dados quantos dados de vida gastar pra recuperar PV */
public record PedidoDeDescansoCurto(@PositiveOrZero(message = "Não dá pra gastar dados negativos") int dados) {
}
