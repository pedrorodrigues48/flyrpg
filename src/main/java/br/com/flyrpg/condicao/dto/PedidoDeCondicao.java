package br.com.flyrpg.condicao.dto;

import br.com.flyrpg.regras.dnd5e.Condicao;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

public record PedidoDeCondicao(@NotNull(message = "Informe a condição") @Schema(example = "ENVENENADO") Condicao condicao) {
}
