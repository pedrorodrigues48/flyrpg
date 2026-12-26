package br.com.flyrpg.op.dto;

import java.util.List;

/** @param avisos o que ficou de fora, e por quê */
public record AgenteImportadoDto(AgenteDto agente, List<String> avisos) {
}
