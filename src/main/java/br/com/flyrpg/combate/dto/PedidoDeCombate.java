package br.com.flyrpg.combate.dto;

/**
 * Começar um combate.
 *
 * @param encontroId  um encontro salvo, para os monstros já entrarem; pode ser null
 * @param incluirGrupo coloca os personagens da mesa no combate
 */
public record PedidoDeCombate(Long encontroId, boolean incluirGrupo) {
}
