package br.com.flyrpg.mapa.dto;

import jakarta.validation.constraints.NotNull;

public record PedidoDeMovimento(
        @NotNull(message = "Informe a coluna") Integer x,
        @NotNull(message = "Informe a linha") Integer y) {
}
