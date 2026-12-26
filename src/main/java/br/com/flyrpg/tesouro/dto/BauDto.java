package br.com.flyrpg.tesouro.dto;

import br.com.flyrpg.regras.dnd5e.Bolsa;
import java.util.List;

/** @param comigo o que o personagem desta pessoa carrega, para escolher o que guardar; null se ela não tem um na mesa */
public record BauDto(Bolsa moedas, List<Linha> itens, Comigo comigo) {

    public record Linha(String codigo, String nome, int quantidade, String descricao) {
    }

    public record Comigo(String nome, Bolsa bolsa, List<Linha> itens) {
    }
}
