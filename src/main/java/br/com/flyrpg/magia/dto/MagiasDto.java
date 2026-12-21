package br.com.flyrpg.magia.dto;

import br.com.flyrpg.regras.dnd5e.Atributo;
import java.util.List;

/**
 * A parte de magia da ficha.
 *
 * @param cd             CD das salvaguardas contra as magias do personagem
 * @param limiteDeMagias quantas pode preparar (ou conhecer) agora
 * @param dePacto        Bruxo: os espaços voltam no descanso curto
 */
public record MagiasDto(String classe, Atributo atributo, int cd, int bonusDeAtaque, boolean prepara,
                        int limiteDeTruques, int limiteDeMagias,
                        List<MagiaDto> truques, List<MagiaDto> magias,
                        List<EspacoDto> espacos, boolean dePacto, MagiaDto concentrandoEm) {

    public record MagiaDto(String codigo, String nome, int circulo, boolean concentracao, boolean ritual) {
    }

    public record EspacoDto(int circulo, int maximo, int disponiveis) {
    }
}
