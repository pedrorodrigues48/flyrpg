package br.com.flyrpg.regras.dnd5e;

/**
 * Uma linha do inventário: qual item e quantos.
 *
 * @param codigo                identifica o item; dois itens com o mesmo código viram uma linha só
 * @param pesoUnitarioEmLibras  peso de uma unidade
 */
public record ItemNoInventario(String codigo, String nome, CategoriaDeItem categoria,
                               double pesoUnitarioEmLibras, int quantidade) {

    public static final int TAMANHO_MAXIMO_DO_NOME = 60;

    public ItemNoInventario {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("Item precisa de código");
        }
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Item precisa de nome");
        }
        nome = nome.strip();
        if (nome.length() > TAMANHO_MAXIMO_DO_NOME) {
            throw new IllegalArgumentException("Nome do item com mais de " + TAMANHO_MAXIMO_DO_NOME + " letras");
        }
        if (pesoUnitarioEmLibras < 0) {
            throw new IllegalArgumentException("Peso não pode ser negativo");
        }
        if (quantidade < 1) {
            throw new IllegalArgumentException("Quantidade precisa ser pelo menos 1, veio " + quantidade);
        }
    }

    public static ItemNoInventario de(Item item, int quantidade) {
        return new ItemNoInventario(item.codigo(), item.nome(), item.categoria(), item.pesoEmLibras(), quantidade);
    }

    public static ItemNoInventario de(Armadura armadura) {
        return new ItemNoInventario(armadura.codigo(), armadura.nome(), CategoriaDeItem.ARMADURA, armadura.peso(), 1);
    }

    /**
     * Um item que o jogador inventou. O peso vem na unidade que ele usa (kg ou lb).
     * O código sai do nome: "Carta da Tia" vira "proprio-carta-da-tia".
     */
    public static ItemNoInventario proprio(String nome, double peso, UnidadeDePeso unidade, int quantidade) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Item precisa de nome");
        }
        return new ItemNoInventario(CodigoProprio.de(nome), nome, CategoriaDeItem.PROPRIO,
                unidade.paraLibras(peso), quantidade);
    }

    public double pesoTotalEmLibras() {
        return pesoUnitarioEmLibras * quantidade;
    }

    public ItemNoInventario comQuantidade(int novaQuantidade) {
        return new ItemNoInventario(codigo, nome, categoria, pesoUnitarioEmLibras, novaQuantidade);
    }

    /** O mesmo item com outro código: o portal inteiro divide os códigos, e o do nome pode já ter dono. */
    public ItemNoInventario comCodigo(String novoCodigo) {
        return new ItemNoInventario(novoCodigo, nome, categoria, pesoUnitarioEmLibras, quantidade);
    }
}
