package br.com.flyrpg.loja.dto;

import br.com.flyrpg.regras.dnd5e.GrupoDeItem;
import jakarta.validation.constraints.NotNull;

/** Todos os itens de um grupo do SRD de uma vez: "ARMA", "AVENTURA"... */
public record PedidoDeGrupo(@NotNull(message = "Escolha um grupo") GrupoDeItem grupo) {
}
