package br.com.flyrpg.personagem.dto;

import br.com.flyrpg.personagem.RolagemDeAtributosSalva;
import br.com.flyrpg.regras.dnd5e.RolagemDeAtributos.ValorRolado;
import java.util.List;

/**
 * @param valores  os seis números pra distribuir entre os atributos
 * @param detalhes os 4d6 de cada um, com o dado descartado
 */
public record RolagemDeAtributosDto(Long id, List<Integer> valores, List<ValorRolado> detalhes) {

    public static RolagemDeAtributosDto de(RolagemDeAtributosSalva rolagem) {
        return new RolagemDeAtributosDto(rolagem.getId(), rolagem.numeros(), rolagem.getValores());
    }
}
