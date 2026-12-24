package br.com.flyrpg.tesouro.dto;

import br.com.flyrpg.regras.dnd5e.ItemMagico;
import java.util.Set;

/**
 * @param valorEmPo quanto valem as moedas e as coisas comuns juntas
 * @param objetos   se entram coisas do catálogo, e não só moedas
 */
public record PedidoDeSorteio(int valorEmPo, boolean objetos, int magicos, Set<ItemMagico.Raridade> raridades) {
}
