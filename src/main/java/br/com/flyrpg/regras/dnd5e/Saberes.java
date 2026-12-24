package br.com.flyrpg.regras.dnd5e;

import java.util.Set;

/**
 * Os idiomas e as ferramentas que uma raça, um antecedente ou uma classe dá.
 *
 * @param idiomas              os que já vêm
 * @param idiomasAEscolher     quantos o jogador escolhe
 * @param opcoesDeFerramenta   de onde escolhe a ferramenta; vazio é qualquer uma
 */
public record Saberes(Set<String> idiomas, int idiomasAEscolher, Set<String> ferramentas, int ferramentasAEscolher,
                      Set<String> opcoesDeFerramenta) {

    public static final Saberes NENHUM = new Saberes(Set.of(), 0, Set.of(), 0, Set.of());

    public Saberes {
        idiomas = idiomas == null ? Set.of() : Set.copyOf(idiomas);
        ferramentas = ferramentas == null ? Set.of() : Set.copyOf(ferramentas);
        opcoesDeFerramenta = opcoesDeFerramenta == null ? Set.of() : Set.copyOf(opcoesDeFerramenta);
    }

    public static Saberes idiomas(int aEscolher, String... idiomas) {
        return new Saberes(Set.of(idiomas), aEscolher, Set.of(), 0, Set.of());
    }

    public static Saberes ferramentas(String... ferramentas) {
        return new Saberes(Set.of(), 0, Set.of(ferramentas), 0, Set.of());
    }

    public static Saberes aEscolher(int quantas, Set<String> opcoes) {
        return new Saberes(Set.of(), 0, Set.of(), quantas, opcoes);
    }
}
