package br.com.flyrpg.regras.op;

/** O grau de treinamento numa perícia, com o bônus e o NEX a partir do qual existe. */
public enum Treino {
    DESTREINADO("Destreinado", 0, 0),
    TREINADO("Treinado", 5, 5),
    VETERANO("Veterano", 10, 35),
    EXPERT("Expert", 15, 70);

    private final String nome;
    private final int bonus;
    private final int nexMinimo;

    Treino(String nome, int bonus, int nexMinimo) {
        this.nome = nome;
        this.bonus = bonus;
        this.nexMinimo = nexMinimo;
    }

    public String nome() {
        return nome;
    }

    public int bonus() {
        return bonus;
    }

    public int nexMinimo() {
        return nexMinimo;
    }

    /** O grau seguinte; o expert continua expert. */
    public Treino proximo() {
        return values()[Math.min(ordinal() + 1, EXPERT.ordinal())];
    }
}
