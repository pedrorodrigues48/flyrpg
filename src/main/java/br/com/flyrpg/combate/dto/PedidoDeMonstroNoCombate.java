package br.com.flyrpg.combate.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/** Mais monstros no combate: um do SRD (codigo) ou da campanha (monstroId). */
public record PedidoDeMonstroNoCombate(String codigo, Long monstroId,
                                       @Min(value = 1, message = "A quantidade vai de 1 a 50")
                                       @Max(value = 50, message = "A quantidade vai de 1 a 50") int quantidade) {
}
