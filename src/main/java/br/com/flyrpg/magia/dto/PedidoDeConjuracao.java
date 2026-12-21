package br.com.flyrpg.magia.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * @param magia   código da magia
 * @param circulo o espaço gasto (pode ser maior que o círculo da magia). Truque e ritual não gastam.
 * @param ritual  conjurar como ritual: leva mais tempo, mas não gasta espaço
 */
public record PedidoDeConjuracao(@NotBlank(message = "Informe a magia") String magia,
                                 int circulo, boolean ritual) {
}
