package br.com.flyrpg.condicao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PositiveOrZero;

/** @param dados quantos dados de vida gastar pra recuperar PV */
public record PedidoDeDescansoCurto(@PositiveOrZero(message = "Não dá pra gastar dados negativos") @Schema(example = "1") int dados) {
}
