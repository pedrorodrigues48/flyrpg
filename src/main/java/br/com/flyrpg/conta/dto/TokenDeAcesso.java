package br.com.flyrpg.conta.dto;

/**
 * A resposta do login. O cliente manda o token em toda requisição, no
 * cabeçalho "Authorization: Bearer &lt;token&gt;".
 */
public record TokenDeAcesso(String token, String tipo, long expiraEmSegundos) {
}
