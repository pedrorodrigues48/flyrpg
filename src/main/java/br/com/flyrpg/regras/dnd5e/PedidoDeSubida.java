package br.com.flyrpg.regras.dnd5e;

import java.util.Set;

/**
 * O que o jogador escolhe ao subir de nível.
 *
 * @param metodoDePv média fixa ou rolagem do dado de vida
 * @param aumento    o aumento de atributo, só nos níveis em que a classe dá um. Nos outros, null.
 * @param talento    no lugar do aumento, ou null
 * @param classe     em qual classe sobe; null é a primeira. Pode ser uma que ele ainda não tem
 * @param pericias   as que a classe nova deixa escolher
 */
public record PedidoDeSubida(MetodoDePv metodoDePv, AumentoDeAtributo aumento, Talento talento, Classe classe,
                             Set<Pericia> pericias) {

    public PedidoDeSubida {
        pericias = pericias == null ? Set.of() : Set.copyOf(pericias);
    }

    public PedidoDeSubida(MetodoDePv metodoDePv, AumentoDeAtributo aumento) {
        this(metodoDePv, aumento, null, null, Set.of());
    }

    public static PedidoDeSubida pelaMedia() {
        return new PedidoDeSubida(MetodoDePv.MEDIA, null);
    }

    public static PedidoDeSubida rolando() {
        return new PedidoDeSubida(MetodoDePv.ROLAGEM, null);
    }

    public PedidoDeSubida com(AumentoDeAtributo novoAumento) {
        return new PedidoDeSubida(metodoDePv, novoAumento, talento, classe, pericias);
    }

    public PedidoDeSubida com(Talento novoTalento) {
        return new PedidoDeSubida(metodoDePv, aumento, novoTalento, classe, pericias);
    }

    public PedidoDeSubida em(Classe novaClasse, Pericia... escolhidas) {
        return new PedidoDeSubida(metodoDePv, aumento, talento, novaClasse, Set.of(escolhidas));
    }
}
