package br.com.flyrpg.mapa.dto;

import jakarta.validation.constraints.NotNull;

/** @param altura não precisa quando há imagem: as linhas saem da proporção dela, para as casas ficarem quadradas */
public record PedidoDeGrade(@NotNull(message = "Informe quantas colunas") Integer largura, Integer altura) {
}
