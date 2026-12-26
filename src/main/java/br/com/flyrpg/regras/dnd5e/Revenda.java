package br.com.flyrpg.regras.dnd5e;

/** Quanto uma loja paga por um item usado. */
public final class Revenda {

    private Revenda() {
    }

    /** Por unidade. Vazia quando a loja não compra: item sem preço no catálogo, ou que daria menos de 1 PC. */
    public static Bolsa paga(Item item, int porcento) {
        if (item.preco() == null) {
            return Bolsa.VAZIA;
        }
        return Bolsa.comValor((long) item.preco().quantidade() * item.preco().moeda().valorEmPc() * porcento / 100);
    }
}
