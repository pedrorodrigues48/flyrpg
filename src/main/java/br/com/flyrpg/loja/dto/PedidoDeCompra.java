package br.com.flyrpg.loja.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/** Comprar ou vender. */
public record PedidoDeCompra(@NotBlank(message = "Escolha um item") String codigo,
                             @Min(value = 1, message = "A quantidade é pelo menos 1")
                             @Max(value = 20, message = "São até 20 por vez") int quantidade) {
}
