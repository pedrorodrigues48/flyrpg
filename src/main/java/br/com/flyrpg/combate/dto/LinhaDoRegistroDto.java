package br.com.flyrpg.combate.dto;

import java.time.Instant;

/**
 * Uma linha do registro do combate, com o texto de quem pediu.
 *
 * @param secreta    só o mestre vê; para os jogadores, a linha nem vem
 * @param desfazivel se o mestre pode voltar atrás quando ela é a última; sempre false para os jogadores
 */
public record LinhaDoRegistroDto(long id, int rodada, String texto, boolean secreta, boolean desfazivel, Instant criadoEm) {
}
