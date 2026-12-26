package br.com.flyrpg.comum;

/**
 * Alguém deixou de participar de uma campanha. A mesa ao vivo fecha a conexão que ficou aberta.
 *
 * @param usuarioId quem saiu, ou null quando a campanha acabou e saem todos
 */
public record SaiuDaCampanha(long campanhaId, Long usuarioId) {
}
