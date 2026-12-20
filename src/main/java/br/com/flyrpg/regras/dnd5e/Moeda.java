package br.com.flyrpg.regras.dnd5e;

/**
 * As cinco moedas do SRD, da menor pra maior.
 * 1 PL = 10 PO; 1 PO = 2 PE = 10 PP = 100 PC.
 */
public enum Moeda {
    PC("Peça de cobre", 1),
    PP("Peça de prata", 10),
    PE("Peça de electro", 50),
    PO("Peça de ouro", 100),
    PL("Peça de platina", 1_000);

    /** Quantas moedas pesam 1 libra, em qualquer metal. */
    public static final int MOEDAS_POR_LIBRA = 50;

    private final String nome;
    private final int valorEmPc;

    Moeda(String nome, int valorEmPc) {
        this.nome = nome;
        this.valorEmPc = valorEmPc;
    }

    public String nome() {
        return nome;
    }

    /** Quanto uma moeda vale em peças de cobre: a régua comum pra comparar preços. */
    public int valorEmPc() {
        return valorEmPc;
    }
}
