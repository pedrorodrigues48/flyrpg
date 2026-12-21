package br.com.flyrpg.condicao.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/** O nível de exaustão, de 0 (nenhuma) a 6 (morte). */
public record PedidoDeExaustao(@Schema(example = "1") int nivel) {
}
