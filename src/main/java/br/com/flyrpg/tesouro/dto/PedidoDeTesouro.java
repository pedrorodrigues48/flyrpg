package br.com.flyrpg.tesouro.dto;

import br.com.flyrpg.inventario.dto.PedidoDeItem;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * O mestre entrega tesouros: cada entrega diz quem recebe, quantas moedas e quais itens.
 *
 * @param descricao de onde veio ("Baú da cripta"); aparece no registro da mesa
 */
public record PedidoDeTesouro(
        @Size(max = 120, message = "A descrição pode ter até 120 caracteres") @Schema(example = "Baú da cripta")
        String descricao,

        @NotEmpty(message = "Escolha pelo menos um jogador") @Size(max = 12) @Valid
        List<Entrega> entregas) {

    public PedidoDeTesouro {
        descricao = descricao == null ? "" : descricao.strip();
    }

    /** O que um membro da mesa recebe. As moedas são em cada tipo; itens do catálogo do SRD. */
    public record Entrega(
            @NotNull(message = "Informe quem recebe") Long membroId,
            @Min(0) @Max(1_000_000) int pc, @Min(0) @Max(1_000_000) int pp, @Min(0) @Max(1_000_000) int pe,
            @Min(0) @Max(1_000_000) int po, @Min(0) @Max(1_000_000) int pl,
            @Valid @Size(max = 30) List<PedidoDeItem> itens) {

        public Entrega {
            itens = itens == null ? List.of() : itens;
        }
    }
}
