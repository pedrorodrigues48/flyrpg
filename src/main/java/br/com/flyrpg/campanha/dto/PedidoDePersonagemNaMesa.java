package br.com.flyrpg.campanha.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** @param personagemId com quem a pessoa vai jogar; null para escolher depois */
public record PedidoDePersonagemNaMesa(@Schema(example = "1") Long personagemId) {
}
