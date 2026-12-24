package br.com.flyrpg.tabela.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** @param texto um resultado por linha */
public record PedidoDeTabela(
        @NotBlank(message = "Dê um nome à tabela") @Size(max = 80, message = "O nome pode ter até 80 letras") String nome,
        @NotBlank(message = "Escreva pelo menos um resultado")
        @Size(max = 20_000, message = "A tabela pode ter até 20 mil letras") String texto) {

    public PedidoDeTabela {
        nome = nome == null ? null : nome.strip();
    }
}
