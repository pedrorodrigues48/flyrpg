package br.com.flyrpg.conta.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/** O JSON de quem confirma com a senha, em POST /api/contas/eu/apagar. */
public record PedidoComSenha(@NotBlank(message = "Informe a senha") @Schema(example = "dado-de-vinte") String senha) {
}
