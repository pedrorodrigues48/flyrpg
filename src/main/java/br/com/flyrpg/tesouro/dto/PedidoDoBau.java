package br.com.flyrpg.tesouro.dto;

import br.com.flyrpg.inventario.dto.PedidoDeItem;
import br.com.flyrpg.regras.dnd5e.Bolsa;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.List;

/** O que entra ou sai do baú. A descrição ("Covil do dragão") só vale quando é o mestre que põe. */
public record PedidoDoBau(
        @Size(max = 120, message = "A descrição pode ter até 120 caracteres") String descricao,
        @Min(0) @Max(1_000_000) int pc, @Min(0) @Max(1_000_000) int pp, @Min(0) @Max(1_000_000) int pe,
        @Min(0) @Max(1_000_000) int po, @Min(0) @Max(1_000_000) int pl,
        @Valid @Size(max = 30) List<PedidoDeItem> itens) {

    public PedidoDoBau {
        descricao = descricao == null ? "" : descricao.strip();
        itens = itens == null ? List.of() : itens;
    }

    public Bolsa moedas() {
        return new Bolsa(pc, pp, pe, po, pl);
    }
}
