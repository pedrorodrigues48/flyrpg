package br.com.flyrpg.op.dto;

import br.com.flyrpg.dados.dto.RolagemDto;

/** O que volta das rolagens da ficha, com o agente como ficou. */
public final class ResultadosDoAgente {

    private ResultadosDoAgente() {
    }

    public record PericiaRolada(RolagemDto rolagem, AgenteDto agente) {
    }

    public record AtaqueDoAgenteRolado(String nome, RolagemDto d20, boolean critico, RolagemDto dano, String tipoDeDano,
                                       AgenteDto agente) {
    }

    /**
     * @param dt    a do teste de Ocultismo, que segura o preço
     * @param dano  null se o ritual não causa dano na forma usada
     */
    public record RitualConjurado(String nome, int pe, RolagemDto ocultismo, int dt, boolean passou, int sanidadePerdida,
                                  RolagemDto dano, String tipoDeDano, AgenteDto agente) {
    }
}
