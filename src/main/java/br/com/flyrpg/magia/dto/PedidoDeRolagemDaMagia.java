package br.com.flyrpg.magia.dto;

import br.com.flyrpg.dados.Modo;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Rolar de novo uma magia que já está ativa (Raio Lunar, Arma Espiritual), sem gastar espaço.
 *
 * @param circulo o círculo em que foi conjurada; 0 em truque
 */
public record PedidoDeRolagemDaMagia(@Schema(example = "2") int circulo, @Schema(example = "NORMAL") Modo modo,
                                     @Schema(example = "mago") String classe) {

    public PedidoDeRolagemDaMagia {
        modo = modo == null ? Modo.NORMAL : modo;
    }
}
