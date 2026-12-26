package br.com.flyrpg.ataque.dto;

import br.com.flyrpg.regras.dnd5e.Ataque;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * @param dePacto se o espaço é dos de pacto, de quem também é Bruxo
 * @param critico se o ataque foi um acerto crítico
 * @param jeito   como a arma foi usada; null para o jeito principal
 */
public record PedidoDeDestruicao(@Min(1) @Max(9) int circulo, boolean dePacto, boolean mortoVivoOuInfero, boolean critico,
                                 Ataque.Jeito jeito) {
}
