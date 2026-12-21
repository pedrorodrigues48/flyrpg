package br.com.flyrpg.campanha.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** O JSON de criar e de editar uma campanha. */
public record PedidoDeCampanha(
        @NotBlank(message = "Dê um nome à campanha")
        @Size(max = 80, message = "O nome pode ter até 80 caracteres")
        @Schema(example = "A Mina Perdida")
        String nome,

        @Size(max = 2000, message = "A descrição pode ter até 2000 caracteres")
        @Schema(example = "Sextas à noite. Nível inicial 1.")
        String descricao) {

    public PedidoDeCampanha {
        nome = nome == null ? null : nome.strip();
        descricao = descricao == null ? "" : descricao.strip();
    }
}
