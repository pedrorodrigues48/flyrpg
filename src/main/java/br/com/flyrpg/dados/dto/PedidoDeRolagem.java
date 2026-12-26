package br.com.flyrpg.dados.dto;

import br.com.flyrpg.dados.Modo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * O JSON de POST /api/rolagens.
 *
 * @param expressao  "1d20+5", "2d6+1d4-1"...
 * @param modo       NORMAL (se vier vazio), VANTAGEM ou DESVANTAGEM; no OP, FICA_O_MAIOR ou FICA_O_MENOR
 * @param descricao  opcional, pra lembrar do que era: "Ataque com a espada longa"
 * @param personagemId opcional: a ficha de onde veio; leva a rolagem para a campanha dele
 * @param campanhaId   opcional: rolar direto na mesa dessa campanha
 * @param secreta      só o mestre pode: a mesa não vê
 */
public record PedidoDeRolagem(
        @NotBlank(message = "Informe a expressão, por exemplo 1d20+5")
        @Size(max = 60, message = "A expressão pode ter até 60 caracteres")
        @Schema(example = "1d20+5")
        String expressao,

        @Schema(example = "VANTAGEM")
        Modo modo,

        @Size(max = 80, message = "A descrição pode ter até 80 caracteres")
        @Schema(example = "Ataque com o machado")
        String descricao,

        Long personagemId,

        Long campanhaId,

        boolean secreta) {

    public PedidoDeRolagem {
        modo = modo == null ? Modo.NORMAL : modo;
        descricao = descricao == null || descricao.isBlank() ? null : descricao.strip();
    }
}
