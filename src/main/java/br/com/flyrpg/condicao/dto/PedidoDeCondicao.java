package br.com.flyrpg.condicao.dto;

import br.com.flyrpg.regras.dnd5e.Condicao;
import jakarta.validation.constraints.NotNull;

public record PedidoDeCondicao(@NotNull(message = "Informe a condição") Condicao condicao) {
}
