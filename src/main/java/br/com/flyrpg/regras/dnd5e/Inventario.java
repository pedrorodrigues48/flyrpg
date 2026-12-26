package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Tudo o que o personagem carrega: itens e moedas. Imutável: cada operação devolve um inventário novo.
 */
public record Inventario(List<ItemNoInventario> itens, Bolsa bolsa) {

    public static final Inventario VAZIO = new Inventario(List.of(), Bolsa.VAZIA);

    public Inventario {
        itens = List.copyOf(itens);
        if (bolsa == null) {
            bolsa = Bolsa.VAZIA;
        }
    }

    public Optional<ItemNoInventario> item(String codigo) {
        return itens.stream().filter(i -> i.codigo().equals(codigo)).findFirst();
    }

    /** Põe o item. Se já tem um com o mesmo código, soma as quantidades. */
    public Inventario adicionar(ItemNoInventario novo) {
        List<ItemNoInventario> lista = new ArrayList<>(itens);
        Optional<ItemNoInventario> existente = item(novo.codigo());
        if (existente.isPresent()) {
            int posicao = lista.indexOf(existente.get());
            lista.set(posicao, existente.get().comQuantidade(existente.get().quantidade() + novo.quantidade()));
        } else {
            lista.add(novo);
        }
        return new Inventario(lista, bolsa);
    }

    /** Tira algumas unidades. Se zerar, a linha some. */
    public Inventario remover(String codigo, int quantidade) {
        if (quantidade < 1) {
            throw new IllegalArgumentException("Quantidade precisa ser pelo menos 1, veio " + quantidade);
        }
        ItemNoInventario existente = item(codigo).orElseThrow(() ->
                new RegraVioladaException(List.of("Não tem esse item no inventário: " + codigo)));
        if (quantidade > existente.quantidade()) {
            throw new RegraVioladaException(List.of("Só tem " + existente.quantidade() + " de "
                    + existente.nome() + ", não dá pra tirar " + quantidade));
        }
        List<ItemNoInventario> lista = new ArrayList<>(itens);
        int posicao = lista.indexOf(existente);
        if (quantidade == existente.quantidade()) {
            lista.remove(posicao);
        } else {
            lista.set(posicao, existente.comQuantidade(existente.quantidade() - quantidade));
        }
        return new Inventario(lista, bolsa);
    }

    /** Paga com a bolsa e põe o item. Sem dinheiro, nada muda. */
    public Inventario comprar(Item item, int quantidade) {
        if (quantidade < 1) {
            throw new IllegalArgumentException("Quantidade precisa ser pelo menos 1, veio " + quantidade);
        }
        Bolsa depois = bolsa.pagar(new Preco(item.preco().quantidade() * quantidade, item.preco().moeda()));
        return new Inventario(itens, depois).adicionar(ItemNoInventario.de(item, quantidade));
    }

    public Inventario comBolsa(Bolsa novaBolsa) {
        return new Inventario(itens, novaBolsa);
    }

    /** Peso dos itens mais o das moedas, em libras. */
    public double pesoEmLibras() {
        double total = bolsa.pesoEmLibras();
        for (ItemNoInventario item : itens) {
            total += item.pesoTotalEmLibras();
        }
        return total;
    }

    public Carga carga(int forca, Tamanho tamanho, boolean regraVariante) {
        return Carga.de(forca, tamanho, pesoEmLibras(), regraVariante);
    }
}
