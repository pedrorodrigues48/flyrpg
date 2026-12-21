package br.com.flyrpg.inventario.dto;

/**
 * O que o personagem está vestindo: { "armadura": "cota-de-malha", "escudo": true }.
 * Armadura nula = sem armadura. Os dois precisam estar no inventário.
 */
public record PedidoDeEquipamento(String armadura, boolean escudo) {
}
