package br.com.flyrpg.regras.op;

/** Os tipos de dano, para as resistências das ameaças casarem com o que as armas e os rituais causam. */
public enum DanoDoOp {
    BALISTICO("Balístico"),
    CORTE("Corte"),
    IMPACTO("Impacto"),
    PERFURACAO("Perfuração"),
    ELETRICIDADE("Eletricidade"),
    FOGO("Fogo"),
    FRIO("Frio"),
    QUIMICO("Químico"),
    MENTAL("Mental"),
    CONHECIMENTO("Conhecimento"),
    ENERGIA("Energia"),
    MORTE("Morte"),
    SANGUE("Sangue"),
    MEDO("Medo");

    private final String nome;

    DanoDoOp(String nome) {
        this.nome = nome;
    }

    public String nome() {
        return nome;
    }
}
