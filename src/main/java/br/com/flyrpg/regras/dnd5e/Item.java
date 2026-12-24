package br.com.flyrpg.regras.dnd5e;

/**
 * Um item do catálogo (SRD), com peso e preço.
 *
 * @param pesoEmLibras peso de uma unidade, em libras como no SRD
 * @param arma         o dano e as propriedades, quando a categoria é ARMA; senão, null
 */
public record Item(String codigo, String nome, CategoriaDeItem categoria, double pesoEmLibras, Preco preco,
                   Arma arma) {

    public Item {
        if (pesoEmLibras < 0) {
            throw new IllegalArgumentException("Peso não pode ser negativo: " + codigo);
        }
        if ((categoria == CategoriaDeItem.ARMA) != (arma != null)) {
            throw new IllegalArgumentException("Uma arma precisa do dano e das propriedades: " + codigo);
        }
    }

    /** Um item que não é arma. */
    public static Item comum(String codigo, String nome, CategoriaDeItem categoria, double pesoEmLibras, Preco preco) {
        return new Item(codigo, nome, categoria, pesoEmLibras, preco, null);
    }
}
