package br.com.flyrpg.combate.dto;

import java.util.List;

/**
 * @param texto  o que foi desfeito
 * @param avisos os personagens que não voltaram, porque a ficha mudou depois
 */
public record DesfeitoDto(CombateDto combate, String texto, List<String> avisos) {
}
