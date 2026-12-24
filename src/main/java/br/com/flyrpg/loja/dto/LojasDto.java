package br.com.flyrpg.loja.dto;

import br.com.flyrpg.regras.dnd5e.Bolsa;
import br.com.flyrpg.regras.dnd5e.Preco;
import java.util.List;

/**
 * @param personagem quem está comprando; null para o mestre e para quem ainda não escolheu
 * @param bolsa      as moedas dele
 */
public record LojasDto(List<LojaDto> lojas, String personagem, Bolsa bolsa) {

    /** @param vende o que o personagem carrega e esta loja compra, com o preço */
    public record LojaDto(Long id, String nome, String descricao, boolean aberta, int compraPor,
                          List<Prateleira> itens, List<Venda> vende) {
    }

    public record Prateleira(Long id, String codigo, String nome, String descricao, Preco preco, Integer estoque) {
    }

    /** @param paga por unidade, ex.: "7 pp, 1 po" */
    public record Venda(String codigo, String nome, int quantidade, String paga) {
    }
}
