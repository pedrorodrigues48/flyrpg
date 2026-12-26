package br.com.flyrpg.mapa.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;

/**
 * Ou o personagem de alguém da mesa (personagemId) ou uma marca do mestre (nome).
 * Um monstro do combate vai pelo combatenteId.
 * A casa é opcional: sem ela, a ficha vai para a primeira casa livre.
 */
public record PedidoDeFicha(
        @Schema(example = "1") Long personagemId,
        @Size(max = 40, message = "O nome pode ter até 40 caracteres") @Schema(example = "Goblin 1") String nome,
        @Schema(example = "7") Long combatenteId,
        Integer x,
        Integer y) {

    public PedidoDeFicha {
        nome = nome == null ? null : nome.strip();
    }
}
