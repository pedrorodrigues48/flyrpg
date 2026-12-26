package br.com.flyrpg.combate.dto;

import br.com.flyrpg.dados.Modo;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * @param modo       no D&D, a vantagem ou desvantagem que o jogador tem; a das condições o servidor já soma
 * @param dadosAMais no OP, uma ajuda ou penalidade do momento
 */
public record PedidoDeIniciativa(Modo modo,
                                 @Min(value = -10, message = "São dados demais")
                                 @Max(value = 10, message = "São dados demais") int dadosAMais) {

    public PedidoDeIniciativa {
        modo = modo == null ? Modo.NORMAL : modo;
    }
}
