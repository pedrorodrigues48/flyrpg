package br.com.flyrpg.inventario.dto;

import br.com.flyrpg.dados.dto.RolagemDto;

/**
 * @param rolagem       null se a cura é um número fixo
 * @param pvRecuperados pode ser menos do que rolou: o PV não passa do máximo
 */
public record PocaoBebidaDto(String nome, RolagemDto rolagem, int pvRecuperados, InventarioDto inventario) {
}
