package br.com.flyrpg.encontro.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record PedidoDeEncontro(
        @NotBlank(message = "Dê um nome ao encontro") @Size(max = 120, message = "O nome pode ter até 120 caracteres")
        @Schema(example = "Emboscada na estrada")
        String nome,

        @NotNull(message = "Informe as criaturas") @Size(max = 40, message = "No máximo 40 linhas de criaturas")
        @Valid
        List<PedidoDeCriatura> criaturas) {

    public PedidoDeEncontro {
        nome = nome == null ? null : nome.strip();
    }

    /** Um monstro do SRD (codigo) ou da campanha (monstroId), e quantos. */
    public record PedidoDeCriatura(
            @Schema(example = "goblin") String codigo,
            Long monstroId,
            @Min(value = 1, message = "A quantidade vai de 1 a 50") @Max(value = 50, message = "A quantidade vai de 1 a 50")
            int quantidade) {
    }
}
