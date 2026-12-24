package br.com.flyrpg.nivel.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** @param quantidade o que ganhou agora; negativo corrige um engano */
public record PedidoDeXp(@Min(value = -1_000_000, message = "É XP demais de uma vez")
                         @Max(value = 1_000_000, message = "É XP demais de uma vez")
                         @Schema(example = "300") int quantidade) {
}
