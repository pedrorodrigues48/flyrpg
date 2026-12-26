package br.com.flyrpg.conteudo.dto;

import br.com.flyrpg.conteudo.Mudancas.Mudanca;
import br.com.flyrpg.conteudo.Situacao;
import java.util.List;

/**
 * O que alguém liberou, ou pediu para liberar, na campanha. Só o mestre recebe.
 *
 * @param mudancas o que o dono mudou depois da aprovação; vazio se está como o mestre aprovou
 */
public record ConteudoDaCampanhaDto(ConteudoDto conteudo, String dono, Situacao situacao, List<Mudanca> mudancas) {
}
