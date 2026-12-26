package br.com.flyrpg.regras.op;

import java.util.Optional;

/** Os quatro elementos, que se vencem em círculo, e o Medo, que está fora dele. */
public enum Elemento {
    CONHECIMENTO("Conhecimento"),
    ENERGIA("Energia"),
    MORTE("Morte"),
    SANGUE("Sangue"),
    MEDO("Medo");

    private final String nome;

    Elemento(String nome) {
        this.nome = nome;
    }

    public String nome() {
        return nome;
    }

    /** O elemento que fere mais este: Sangue teme Morte, que teme Energia, que teme Conhecimento, que teme Sangue. */
    public Optional<Elemento> fraquezaDe() {
        return Optional.ofNullable(switch (this) {
            case SANGUE -> MORTE;
            case MORTE -> ENERGIA;
            case ENERGIA -> CONHECIMENTO;
            case CONHECIMENTO -> SANGUE;
            case MEDO -> null;
        });
    }
}
