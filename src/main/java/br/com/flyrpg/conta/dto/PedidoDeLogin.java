package br.com.flyrpg.conta.dto;

import jakarta.validation.constraints.NotBlank;

/** O JSON que chega em POST /api/contas/login. */
public record PedidoDeLogin(
        @NotBlank(message = "Informe o e-mail") String email,
        @NotBlank(message = "Informe a senha") String senha) {

    public PedidoDeLogin {
        email = email == null ? null : email.strip();
    }
}
