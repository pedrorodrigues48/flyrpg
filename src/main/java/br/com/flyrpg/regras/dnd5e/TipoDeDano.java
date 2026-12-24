package br.com.flyrpg.regras.dnd5e;

/** Os 13 tipos de dano do SRD 5.1. */
public enum TipoDeDano {
    ACIDO("Ácido"),
    CONCUSSAO("Concussão"),
    CORTANTE("Cortante"),
    ELETRICO("Elétrico"),
    ENERGIA("Energia"),
    FOGO("Fogo"),
    FRIO("Frio"),
    NECROTICO("Necrótico"),
    PERFURANTE("Perfurante"),
    PSIQUICO("Psíquico"),
    RADIANTE("Radiante"),
    TROVEJANTE("Trovejante"),
    VENENO("Veneno");

    private final String nome;

    TipoDeDano(String nome) {
        this.nome = nome;
    }

    public String nome() {
        return nome;
    }
}
