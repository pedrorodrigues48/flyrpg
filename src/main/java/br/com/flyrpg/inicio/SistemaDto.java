package br.com.flyrpg.inicio;

import br.com.flyrpg.regras.Sistema;

/** Um sistema na tela de escolha, com quantos personagens e campanhas a pessoa tem nele. */
public record SistemaDto(Sistema sistema, String nome, long personagens, long campanhas) {
}
