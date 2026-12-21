package br.com.flyrpg.dados.dto;

/**
 * Uma linha do histórico da campanha: quem rolou e o resultado.
 *
 * @param quem       o nome do usuário
 * @param personagem null quando a rolagem não é de um personagem (ex.: a do mestre)
 */
public record RolagemNaMesaDto(String quem, String personagem, boolean secreta, RolagemDto rolagem) {
}
