package br.com.flyrpg.campanha.dto;

import br.com.flyrpg.campanha.Papel;
import br.com.flyrpg.regras.Sistema;

/** Uma campanha na lista "minhas campanhas". */
public record ResumoDeCampanhaDto(Long id, String nome, Sistema sistema, Papel meuPapel, String mestre, int jogadores) {
}
