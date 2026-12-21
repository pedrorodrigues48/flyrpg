package br.com.flyrpg.conta.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/** O JSON que chega em POST /api/contas/login. */
public record PedidoDeLogin(
        @NotBlank(message = "Informe o e-mail") @Schema(example = "pedro@flyrpg.dev") String email,
        @NotBlank(message = "Informe a senha") @Schema(example = "dado-de-vinte") String senha) {

    public PedidoDeLogin {
        email = email == null ? null : email.strip();
    }
}
