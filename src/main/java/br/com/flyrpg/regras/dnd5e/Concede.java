package br.com.flyrpg.regras.dnd5e;

import java.util.List;
import java.util.Map;

/** O que uma característica ou uma opção escolhida nela muda na ficha. */
public interface Concede {

    String codigo();

    String nome();

    String descricao();

    List<Caracteristica.Faixa> efeitos();

    /** Como precisa estar vestido, ou null se tanto faz. */
    Caracteristica.Traje condicao();

    Caracteristica.Usos usos();

    Caracteristica.DanoExtra danoExtra();

    /** Nível → as magias que passam a estar sempre preparadas. */
    Map<Integer, List<String>> magias();

    /** As que se conjuram sem gastar espaço. */
    List<String> aVontade();
}
