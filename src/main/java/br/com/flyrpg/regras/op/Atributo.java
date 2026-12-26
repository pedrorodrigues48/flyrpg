package br.com.flyrpg.regras.op;

public enum Atributo {
    AGILIDADE("Agilidade", "AGI"),
    FORCA("Força", "FOR"),
    INTELECTO("Intelecto", "INT"),
    PRESENCA("Presença", "PRE"),
    VIGOR("Vigor", "VIG");

    private final String nome;
    private final String sigla;

    Atributo(String nome, String sigla) {
        this.nome = nome;
        this.sigla = sigla;
    }

    public String nome() {
        return nome;
    }

    public String sigla() {
        return sigla;
    }
}
