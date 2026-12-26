package br.com.flyrpg.combate.dto;

import br.com.flyrpg.dados.Modo;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Como o mestre rola a ação de um monstro. Pode vir vazio.
 *
 * @param modo     a vantagem ou desvantagem da situação; a das condições do monstro o servidor já soma
 * @param naVistaDaMesa se os jogadores veem a rolagem no histórico; sem isso, só o mestre vê
 */
public record PedidoDeHabilidade(@Schema(example = "NORMAL") Modo modo, boolean naVistaDaMesa) {

    public PedidoDeHabilidade {
        modo = modo == null ? Modo.NORMAL : modo;
    }
}
