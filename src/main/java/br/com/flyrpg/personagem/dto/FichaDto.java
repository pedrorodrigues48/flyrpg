package br.com.flyrpg.personagem.dto;

import br.com.flyrpg.regras.dnd5e.Ficha;

/** O personagem e tudo o que as regras calcularam a partir dele. */
public record FichaDto(PersonagemDto personagem, Ficha ficha) {
}
