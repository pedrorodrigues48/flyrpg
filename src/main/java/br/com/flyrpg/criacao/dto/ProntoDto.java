package br.com.flyrpg.criacao.dto;

/** @param resumo o jeito de jogar, em uma frase */
public record ProntoDto(String codigo, String nome, String raca, String classe, String resumo) {
}
