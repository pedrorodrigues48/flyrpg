package br.com.flyrpg.inventario.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** Pôr em uso (vestir, empunhar) e sintonizar: { "emUso": true, "sintonizado": false }. */
public record PedidoDeUso(@Schema(example = "true") boolean emUso, @Schema(example = "false") boolean sintonizado) {
}
