package br.com.flyrpg.combate.dto;

import br.com.flyrpg.dados.Modo;

/** @param modo a vantagem ou desvantagem que o jogador tem; a das condições o servidor já soma */
public record PedidoDeIniciativa(Modo modo) {

    public PedidoDeIniciativa {
        modo = modo == null ? Modo.NORMAL : modo;
    }
}
