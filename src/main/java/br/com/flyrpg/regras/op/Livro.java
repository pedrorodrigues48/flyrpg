package br.com.flyrpg.regras.op;

import java.util.Collection;
import java.util.Optional;

/** Onde o motor procura o que a ficha cita: o que já vem no FlyRPG e o que a pessoa criou. */
public interface Livro {

    Optional<OrigemDoAgente> origem(String codigo);

    Optional<Poder> poder(String codigo);

    /** Todos, para mostrar o que dá para escolher. */
    Collection<Poder> poderes();

    Optional<Trilha> trilha(String codigo);

    Optional<Ritual> ritual(String codigo);

    Optional<ArmaDoAgente> arma(String codigo);

    Optional<ItemDoAgente> item(String codigo);
}
