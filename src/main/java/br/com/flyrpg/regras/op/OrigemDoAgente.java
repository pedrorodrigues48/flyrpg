package br.com.flyrpg.regras.op;

import java.util.List;

/** De onde a pessoa vem: duas perícias e um poder. Sem perícias, quem escolhe as duas é o mestre. */
public record OrigemDoAgente(String codigo, String nome, String descricao, List<Pericia> pericias, PoderDaOrigem poder,
                             List<Efeito> efeitos) {

    /** Quantas perícias toda origem treina. */
    public static final int PERICIAS = 2;

    public record PoderDaOrigem(String nome, String descricao) {
    }

    public OrigemDoAgente {
        pericias = pericias == null ? List.of() : List.copyOf(pericias);
        efeitos = efeitos == null ? List.of() : List.copyOf(efeitos);
    }
}
