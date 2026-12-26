package br.com.flyrpg.tesouro.dto;

import java.util.List;

/** @param avisos quem ficou sem alguma parte, e por quê */
public record RecompensaDto(List<EntregaDto> entregas, List<String> avisos) {
}
