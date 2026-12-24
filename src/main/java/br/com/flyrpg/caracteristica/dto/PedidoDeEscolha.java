package br.com.flyrpg.caracteristica.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/** Todas as opções que ficam escolhidas, não só a nova. */
public record PedidoDeEscolha(@NotBlank(message = "Diga a característica") @Schema(example = "guerreiro/estilo-de-luta") String chave,
                              @Size(max = 60, message = "Opções demais") @Schema(example = "[\"defesa\"]") List<@NotBlank String> opcoes) {

    public PedidoDeEscolha {
        opcoes = opcoes == null ? List.of() : opcoes;
    }
}
