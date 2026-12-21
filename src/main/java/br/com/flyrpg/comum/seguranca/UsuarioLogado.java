package br.com.flyrpg.comum.seguranca;

/**
 * Quem está chamando a API, tirado do token. Um controller que recebe
 * {@code UsuarioLogado eu} já ganha o id pronto, sem mexer no JWT.
 */
public record UsuarioLogado(long id) {
}
