package br.com.flyrpg.loja.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** @param compraPor quantos % do preço do catálogo ela paga ao jogador; 0 = não compra */
public record PedidoDeLoja(
        @NotBlank(message = "Dê um nome para a loja") @Size(max = 60, message = "O nome pode ter até 60 letras") String nome,
        @Size(max = 300, message = "A descrição pode ter até 300 letras") String descricao,
        boolean aberta,
        @Min(value = 0, message = "A loja paga de 0% a 100% do preço")
        @Max(value = 100, message = "A loja paga de 0% a 100% do preço") int compraPor) {

    public PedidoDeLoja {
        nome = nome == null ? null : nome.strip();
        descricao = descricao == null ? "" : descricao.strip();
    }
}
