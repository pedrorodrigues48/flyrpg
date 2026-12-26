package br.com.flyrpg.criacao.dto;

import br.com.flyrpg.personagem.dto.PedidoDePersonagem;
import br.com.flyrpg.regras.dnd5e.EquipamentoInicial.Escolha;
import com.fasterxml.jackson.annotation.JsonUnwrapped;
import java.util.List;

/**
 * As escolhas do personagem e, se a pessoa quis, as do equipamento.
 *
 * @param equipamento null para começar de mochila vazia
 */
public record PedidoDeCriacaoCompleta(@JsonUnwrapped PedidoDePersonagem personagem, Equipamento equipamento) {

    /** @param antecedente vazia quando o antecedente é de alguém: ele não tem lista */
    public record Equipamento(List<Escolha> classe, List<Escolha> antecedente) {
    }
}
