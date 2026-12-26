package br.com.flyrpg.tesouro.dto;

import br.com.flyrpg.regras.dnd5e.Bolsa;
import br.com.flyrpg.regras.dnd5e.GeradorDeTesouro;
import java.util.List;

/** Só uma sugestão: nada é entregue até o mestre mandar. */
public record SorteioDto(Bolsa moedas, List<Item> itens) {

    public record Item(String codigo, String nome, int quantidade) {
    }

    public static SorteioDto de(GeradorDeTesouro.Tesouro tesouro) {
        return new SorteioDto(tesouro.moedas(), tesouro.itens().stream()
                .map(a -> new Item(a.item().codigo(), a.item().nome(), a.quantidade())).toList());
    }
}
