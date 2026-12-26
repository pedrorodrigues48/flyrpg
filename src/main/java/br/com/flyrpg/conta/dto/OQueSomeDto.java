package br.com.flyrpg.conta.dto;

import java.util.List;

/**
 * O que acontece se a pessoa apagar a conta, para ela ler antes.
 *
 * @param personagens     os nomes dos que somem
 * @param mesasSoMinhas   campanhas sem mais ninguém: somem junto
 * @param mesasComOutros  campanhas que ela mestra com jogadores: enquanto houver uma, a conta não é apagada
 * @param mesasOndeJogo   campanhas de outros: continuam, sem ela
 * @param conteudos       quantas magias, itens, monstros... ela criou
 */
public record OQueSomeDto(List<String> personagens, List<String> mesasSoMinhas, List<MesaComOutros> mesasComOutros,
                          List<String> mesasOndeJogo, int conteudos) {

    public record MesaComOutros(long id, String nome, int jogadores) {
    }
}
