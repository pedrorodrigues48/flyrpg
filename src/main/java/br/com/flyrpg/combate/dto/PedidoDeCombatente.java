package br.com.flyrpg.combate.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.List;

/**
 * Mudar um combatente. O que vier null fica como está.
 *
 * @param condicoes os códigos (ENVENENADO, CAIDO...) que ele passa a ter: substitui a lista
 * @param concentracao a magia em que o monstro se concentra; vazio para dizer que parou
 */
public record PedidoDeCombatente(
        @Min(value = -20, message = "Iniciativa de -20 a 60") @Max(value = 60, message = "Iniciativa de -20 a 60")
        Integer iniciativa,
        @Min(value = 0, message = "O PV não pode ser negativo") @Max(value = 9999, message = "PV até 9999")
        Integer pvAtual,
        List<String> condicoes,
        @Size(max = 60, message = "O nome da magia vai até 60 letras") String concentracao) {
}
