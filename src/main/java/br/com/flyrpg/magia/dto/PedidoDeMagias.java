package br.com.flyrpg.magia.dto;

import java.util.Set;

/** Os truques e as magias preparadas (ou conhecidas), pelos códigos do SRD. */
public record PedidoDeMagias(Set<String> truques, Set<String> magias) {

    public PedidoDeMagias {
        truques = truques == null ? Set.of() : Set.copyOf(truques);
        magias = magias == null ? Set.of() : Set.copyOf(magias);
    }
}
