package br.com.flyrpg.inventario.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * O que o personagem está vestindo: { "armadura": "cota-de-malha", "escudo": true }.
 * Armadura nula = sem armadura. Os dois precisam estar no inventário.
 */
public record PedidoDeEquipamento(@Schema(example = "cota-de-malha", nullable = true) String armadura,
                                  @Schema(example = "false") boolean escudo) {
}
