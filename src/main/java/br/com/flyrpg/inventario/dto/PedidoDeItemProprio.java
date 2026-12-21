package br.com.flyrpg.inventario.dto;

import br.com.flyrpg.regras.dnd5e.UnidadeDePeso;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;

/** Um item que não está no SRD: { "nome": "Mapa do tesouro", "peso": 0.1, "unidade": "KG" }. */
public record PedidoDeItemProprio(
        @NotBlank(message = "Dê um nome ao item") @Schema(example = "Mapa do tesouro") String nome,
        @PositiveOrZero(message = "O peso não pode ser negativo") @Schema(example = "0.1") double peso,
        @Schema(example = "KG") UnidadeDePeso unidade,
        @Min(value = 1, message = "A quantidade é pelo menos 1") @Schema(example = "1") Integer quantidade) {

    public PedidoDeItemProprio {
        unidade = unidade == null ? UnidadeDePeso.KG : unidade;
        quantidade = quantidade == null ? 1 : quantidade;
    }
}
