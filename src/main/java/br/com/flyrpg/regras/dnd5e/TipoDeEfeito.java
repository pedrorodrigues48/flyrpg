package br.com.flyrpg.regras.dnd5e;

/** Tudo o que um conteúdo (item, talento, raça...) pode mudar nos números da ficha. A lista é fechada. */
public enum TipoDeEfeito {
    /** Soma em um atributo. Alvo: o atributo. */
    ATRIBUTO,
    CA,
    ATAQUE,
    DANO,
    /** Soma em uma salvaguarda, ou em todas se não tiver alvo. Alvo: o atributo. */
    SALVAGUARDA,
    /** Soma em uma perícia. Alvo: a perícia. */
    PERICIA,
    /** Soma no PV máximo. */
    PV,
    /** Soma no deslocamento, em pés. */
    DESLOCAMENTO,
    /** Metade do dano de um tipo. Alvo: o tipo de dano. */
    RESISTENCIA,
    /** Quantas vezes dá para usar. Alvo: o descanso que devolve os usos (CURTO ou LONGO). */
    USOS_POR_DESCANSO,
    /** Uma magia a mais. Alvo: o código da magia. */
    MAGIA_CONCEDIDA
}
