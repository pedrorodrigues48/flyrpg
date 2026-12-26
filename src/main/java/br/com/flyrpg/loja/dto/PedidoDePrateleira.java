package br.com.flyrpg.loja.dto;

import br.com.flyrpg.regras.dnd5e.Preco;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/**
 * @param preco   null para usar o do catálogo
 * @param estoque null quando não acaba
 */
public record PedidoDePrateleira(@NotBlank(message = "Escolha um item") String codigo, Preco preco,
                                 @Min(value = 0, message = "O estoque não pode ser negativo")
                                 @Max(value = 9999, message = "O estoque vai até 9999") Integer estoque) {
}
