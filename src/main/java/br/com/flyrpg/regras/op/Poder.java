package br.com.flyrpg.regras.op;

import java.util.List;

/**
 * Um poder de classe ou paranormal.
 *
 * @param de as classes que podem escolher, ou o elemento do paranormal (vazio é qualquer um)
 */
public record Poder(String codigo, String nome, Tipo tipo, List<String> de, String requisito, String custo,
                    String descricao, List<Efeito> efeitos) {

    public enum Tipo { CLASSE, PARANORMAL }

    /** Troca o poder de classe por um paranormal; nesse NEX a Sanidade não sobe. */
    public static final String TRANSCENDER = "transcender";
    public static final String TREINAMENTO_EM_PERICIA = "treinamento-em-pericia";
    public static final String APRENDER_RITUAL = "aprender-ritual";

    public Poder {
        de = de == null ? List.of() : List.copyOf(de);
        efeitos = efeitos == null ? List.of() : List.copyOf(efeitos);
    }

    public boolean serveParaAClasse(Classe classe) {
        return tipo == Tipo.CLASSE && (de.isEmpty() || de.contains(classe.name()));
    }

    /** O que se escolhe junto com o poder. */
    public enum Escolha { ELEMENTO, RITUAL, PERICIAS }

    /** O que este pede para escolher; null se nada. */
    public Escolha pede() {
        return switch (codigo) {
            case "resistir-a-elemento", "especialista-em-elemento", "mestre-em-elemento" -> Escolha.ELEMENTO;
            case "ritual-predileto" -> Escolha.RITUAL;
            case TREINAMENTO_EM_PERICIA -> Escolha.PERICIAS;
            default -> null;
        };
    }

    /** Os que podem ser escolhidos mais de uma vez. */
    public boolean repete() {
        return List.of(TRANSCENDER, TREINAMENTO_EM_PERICIA, APRENDER_RITUAL, "resistir-a-elemento",
                "especialista-em-elemento", "mestre-em-elemento", "ritual-predileto").contains(codigo);
    }
}
