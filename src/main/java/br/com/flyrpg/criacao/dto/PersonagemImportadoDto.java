package br.com.flyrpg.criacao.dto;

import br.com.flyrpg.personagem.dto.PersonagemDto;
import java.util.List;

/**
 * @param conteudosNovos o que veio junto e agora é da pessoa
 * @param avisos         o que não deu para trazer como estava e precisa ser escolhido de novo
 */
public record PersonagemImportadoDto(PersonagemDto personagem, List<String> conteudosNovos, List<String> avisos) {
}
