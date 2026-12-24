package br.com.flyrpg.nivel.dto;

import br.com.flyrpg.personagem.dto.PersonagemDto;
import br.com.flyrpg.regras.dnd5e.ResultadoDaSubida;
import java.util.List;

/** O que mudou ao subir de nível, pra mostrar ao jogador. */
public record SubidaDeNivelDto(PersonagemDto personagem, int nivel, int pvDoDado, int pvGanhos,
                               int pvMaximoAntes, int pvMaximoDepois,
                               int bonusDeProficiencia, boolean proficienciaSubiu, List<String> ganhos) {

    public static SubidaDeNivelDto de(PersonagemDto personagem, ResultadoDaSubida subida) {
        return new SubidaDeNivelDto(personagem, subida.nivel(), subida.pvDoDado(), subida.pvGanhos(),
                subida.pvMaximoAntes(), subida.pvMaximoDepois(),
                subida.bonusDeProficiencia(), subida.proficienciaSubiu(), subida.ganhos());
    }
}
