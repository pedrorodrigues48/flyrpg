package br.com.flyrpg.ataque.dto;

import br.com.flyrpg.dados.Modo;
import br.com.flyrpg.regras.dnd5e.Ataque;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

/**
 * Como atacar. Pode vir vazio: usa o primeiro jeito da arma.
 *
 * @param modo       a vantagem ou desvantagem da situação; a das condições o servidor já soma
 * @param segundaMao o ataque bônus de quem luta com duas armas leves: sem o modificador no dano
 * @param longe      o alvo está além do alcance normal: ataca com desvantagem
 * @param extras     as chaves dos danos a mais que valem neste ataque (Ataque Furtivo); os de sempre já entram
 */
public record PedidoDeAtaque(@Schema(example = "CORPO_A_CORPO") Ataque.Jeito jeito,
                             @Schema(example = "NORMAL") Modo modo,
                             boolean segundaMao, boolean longe, List<String> extras) {

    public PedidoDeAtaque {
        modo = modo == null ? Modo.NORMAL : modo;
        extras = extras == null ? List.of() : extras;
    }
}
