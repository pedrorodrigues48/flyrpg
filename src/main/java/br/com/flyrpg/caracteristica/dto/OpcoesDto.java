package br.com.flyrpg.caracteristica.dto;

import java.util.List;

/** O que dá para escolher em uma característica. */
public record OpcoesDto(String chave, String nome, int quantas, List<OpcaoDto> opcoes) {

    /**
     * @param circulo só nas magias; 0 é truque
     * @param motivo  por que não dá para escolher agora; null se dá
     */
    public record OpcaoDto(String codigo, String nome, String descricao, Integer circulo, boolean escolhida, String motivo) {
    }
}
