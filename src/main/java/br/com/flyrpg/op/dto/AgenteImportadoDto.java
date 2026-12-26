package br.com.flyrpg.op.dto;

import java.util.List;

/**
 * @param conteudos os nomes do que alguém criou e entrou junto, nesta conta
 * @param avisos o que ficou de fora, e por quê
 */
public record AgenteImportadoDto(AgenteDto agente, List<String> conteudos, List<String> avisos) {
}
