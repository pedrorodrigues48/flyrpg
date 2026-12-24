package br.com.flyrpg.magia.dto;

import br.com.flyrpg.dados.dto.RolagemDto;
import br.com.flyrpg.regras.dnd5e.Magia;
import br.com.flyrpg.regras.dnd5e.RolagemDaMagia;
import br.com.flyrpg.regras.dnd5e.TipoDeDano;
import java.util.List;

/**
 * O que caiu nos dados de uma magia.
 *
 * @param cd     contra quanto o alvo rola a salvaguarda; null se a magia não pede uma
 * @param golpes um só, ou um por ataque (Raio Ardente faz três)
 */
public record MagiaRoladaDto(String codigo, String nome, Integer cd, Magia.Salvaguarda salvaguarda, List<GolpeDto> golpes) {

    /** @param ataque null quando a magia não pede jogada de ataque */
    public record GolpeDto(RolagemDto ataque, boolean critico, List<ValorDto> valores) {
    }

    /**
     * @param rolagem null quando o valor é fixo, sem dado
     * @param metade  o dano de quem passa na salvaguarda, quando é a metade; senão, null
     */
    public record ValorDto(RolagemDaMagia.OQue oQue, TipoDeDano tipo, RolagemDto rolagem, int total, Integer metade) {
    }
}
