package br.com.flyrpg.combate.dto;

import br.com.flyrpg.dados.dto.RolagemDto;
import br.com.flyrpg.regras.dnd5e.Habilidade;
import br.com.flyrpg.regras.dnd5e.Habilidade.DanoDaHabilidade;
import br.com.flyrpg.regras.dnd5e.TipoDeDano;
import java.util.List;

/**
 * O que caiu nos dados do monstro. Só o mestre recebe.
 *
 * @param ataque      null se a habilidade não é um ataque
 * @param critico     20 natural: os dados do ataque já vieram dobrados
 * @param errou       1 natural: erra sempre, e o dano não é rolado
 * @param salvaguarda a que o alvo faz; null se não tem
 */
public record HabilidadeRoladaDto(long combatenteId, String nome, RolagemDto ataque, boolean critico, boolean errou,
                                  Habilidade.Salvaguarda salvaguarda, List<DanoRolado> danos) {

    /**
     * @param rolagem null quando o dano é um número fixo
     * @param valor   nunca é negativo
     */
    public record DanoRolado(TipoDeDano tipo, DanoDaHabilidade.Quando quando, String expressao, int valor,
                             RolagemDto rolagem) {
    }
}
