package br.com.flyrpg.mapa.dto;

import br.com.flyrpg.mapa.Nevoa;

/**
 * O que vier null fica como está.
 *
 * @param ligada  liga ou desliga a névoa
 * @param revelar true revela, false esconde
 * @param area    onde; null para o mapa inteiro
 */
public record PedidoDeNevoa(Boolean ligada, Boolean revelar, Nevoa.Area area) {
}
