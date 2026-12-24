package br.com.flyrpg.magia.dto;

import br.com.flyrpg.dados.Modo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/**
 * @param magia   código da magia
 * @param circulo o espaço gasto (pode ser maior que o círculo da magia). Truque e ritual não gastam;
 *                0 conjura sem espaço o que uma característica deixa à vontade
 * @param modo    a vantagem ou desvantagem do ataque; a das condições o servidor já soma
 * @param ritual  conjurar como ritual: leva mais tempo, mas não gasta espaço
 */
public record PedidoDeConjuracao(@NotBlank(message = "Informe a magia") @Schema(example = "misseis-magicos") String magia,
                                 @Schema(example = "1") int circulo,
                                 @Schema(example = "false") boolean ritual,
                                 @Schema(example = "NORMAL") Modo modo) {

    public PedidoDeConjuracao {
        modo = modo == null ? Modo.NORMAL : modo;
    }
}
