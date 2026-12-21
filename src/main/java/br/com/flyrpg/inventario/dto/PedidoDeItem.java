package br.com.flyrpg.inventario.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/** Ganhar ou comprar um item do SRD: { "codigo": "corda-de-canhamo", "quantidade": 1 }. */
public record PedidoDeItem(
        @NotBlank(message = "Informe o código do item") String codigo,
        @Min(value = 1, message = "A quantidade é pelo menos 1") Integer quantidade) {

    public PedidoDeItem {
        quantidade = quantidade == null ? 1 : quantidade;
    }
}
