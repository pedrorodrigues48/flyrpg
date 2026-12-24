package br.com.flyrpg.conteudo.dto;

import br.com.flyrpg.conteudo.Situacao;

/**
 * Uma campanha do dono, e como está o conteúdo dele nela.
 *
 * @param souMestre o mestre não precisa pedir: libera direto
 * @param situacao  null quando não foi liberado nela
 */
public record CampanhaDoConteudoDto(long campanhaId, String campanha, boolean souMestre, Situacao situacao) {
}
