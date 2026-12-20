package br.com.flyrpg.regras.dnd5e;

/**
 * Um item do catálogo (SRD), com peso e preço.
 *
 * @param pesoEmLibras peso de uma unidade, em libras como no SRD
 */
public record Item(String codigo, String nome, CategoriaDeItem categoria, double pesoEmLibras, Preco preco) {

    public Item {
        if (pesoEmLibras < 0) {
            throw new IllegalArgumentException("Peso não pode ser negativo: " + codigo);
        }
    }
}
