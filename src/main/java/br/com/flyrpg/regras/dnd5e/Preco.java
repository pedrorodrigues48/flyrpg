package br.com.flyrpg.regras.dnd5e;

/** Um preço como o SRD escreve: "15 PO", "5 PP". */
public record Preco(int quantidade, Moeda moeda) {

    public Preco {
        if (quantidade < 0) {
            throw new IllegalArgumentException("Preço não pode ser negativo, veio " + quantidade);
        }
        if (moeda == null) {
            throw new IllegalArgumentException("Preço precisa de uma moeda");
        }
    }

    public static Preco de(int quantidade, Moeda moeda) {
        return new Preco(quantidade, moeda);
    }

    public int emPc() {
        return quantidade * moeda.valorEmPc();
    }

    @Override
    public String toString() {
        return quantidade + " " + moeda;
    }
}
