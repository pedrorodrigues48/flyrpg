package br.com.flyrpg.dados;

/**
 * De onde vem o número de cada dado.
 * No jogo é aleatório; nos testes a gente troca por números fixos.
 */
@FunctionalInterface
public interface FonteAleatoria {

    /** Devolve um número de 1 até {@code faces}. */
    int rolar(int faces);
}
