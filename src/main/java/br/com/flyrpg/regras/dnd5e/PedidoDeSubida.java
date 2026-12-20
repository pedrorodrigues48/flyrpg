package br.com.flyrpg.regras.dnd5e;

/**
 * O que o jogador escolhe ao subir de nível.
 *
 * @param metodoDePv média fixa ou rolagem do dado de vida
 * @param aumento    o aumento de atributo, só nos níveis em que a classe dá um. Nos outros, null.
 */
public record PedidoDeSubida(MetodoDePv metodoDePv, AumentoDeAtributo aumento) {

    public static PedidoDeSubida pelaMedia() {
        return new PedidoDeSubida(MetodoDePv.MEDIA, null);
    }

    public static PedidoDeSubida rolando() {
        return new PedidoDeSubida(MetodoDePv.ROLAGEM, null);
    }

    public PedidoDeSubida com(AumentoDeAtributo novoAumento) {
        return new PedidoDeSubida(metodoDePv, novoAumento);
    }
}
