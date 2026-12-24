package br.com.flyrpg.conta.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** O JSON que chega em PUT /api/contas/eu/senha. */
public record TrocaDeSenha(
        @NotBlank(message = "Informe a senha atual") @Schema(example = "dado-de-vinte") String atual,

        @NotBlank(message = "Informe a senha nova")
        @Size(min = 8, max = 72, message = "A senha precisa ter de 8 a 72 caracteres")
        @Schema(example = "dado-de-doze") String nova) {
}
