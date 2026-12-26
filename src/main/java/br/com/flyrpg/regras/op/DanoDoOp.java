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
    MEDO("Medo"),
    /** Não é dano: nada resiste a ela. Só o mestre escolhe, ao aplicar num alvo. */
    PERDA_DE_VIDA("Perda de vida");

    private final String nome;

    DanoDoOp(String nome) {
        this.nome = nome;
    }

    public String nome() {
        return nome;
    }
}
