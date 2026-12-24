package br.com.flyrpg.caracteristica.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record PedidoDeSubclasse(@NotBlank(message = "Escolha a subclasse") @Schema(example = "campeao") String subclasse) {
}
