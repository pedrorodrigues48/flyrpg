package br.com.flyrpg.criacao.dto;

import br.com.flyrpg.regras.dnd5e.EquipamentoInicial;
import java.util.Map;

/** @param nomes o nome de cada item citado, pelo código */
public record EquipamentoInicialDto(EquipamentoInicial equipamento, Map<String, String> nomes) {
}
