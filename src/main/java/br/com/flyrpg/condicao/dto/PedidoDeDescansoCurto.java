package br.com.flyrpg.condicao.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.PositiveOrZero;
import java.util.Map;

/**
 * @param dados      quantos dados de vida gastar pra recuperar PV, os maiores primeiro
 * @param porTamanho ou quantos de cada tamanho: { "10": 1, "6": 2 }
 */
public record PedidoDeDescansoCurto(@PositiveOrZero(message = "Não dá pra gastar dados negativos") @Schema(example = "1") int dados,
                                    Map<Integer, @PositiveOrZero(message = "Não dá pra gastar dados negativos") Integer> porTamanho) {
}
