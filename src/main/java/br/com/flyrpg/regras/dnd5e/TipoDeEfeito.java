package br.com.flyrpg.regras.dnd5e;

/** Tudo o que um conteúdo (item, talento, raça...) pode mudar nos números da ficha. A lista é fechada. */
public enum TipoDeEfeito {
    /** Soma em um atributo, que assim não passa de 20. Alvo: o atributo. */
    ATRIBUTO,
    /** O atributo passa a ser este valor, se for menor. Alvo: o atributo. */
    ATRIBUTO_MINIMO,
    /** Soma na CA. Alvo: SEM_ARMADURA quando só vale sem armadura e sem escudo. */
    CA,
    /** A CA sem armadura passa a ser este valor + DES. */
    CA_BASE,
    /** Soma no ataque com armas. Alvo: um grupo de armas, ou nenhum. */
    ATAQUE,
    /** Soma no dano com armas. Alvo: um grupo de armas, ou nenhum. */
    DANO,
    /** Soma no ataque com magia. */
    ATAQUE_DE_MAGIA,
    /** Soma na CD das magias. */
    CD_DE_MAGIA,
    /** Soma em uma salvaguarda, ou em todas se não tiver alvo. Alvo: o atributo. */
    SALVAGUARDA,
    /** Soma em uma perícia, ou em todas se não tiver alvo. Alvo: a perícia. */
    PERICIA,
    /** Soma na iniciativa. */
    INICIATIVA,
    /** Soma no bônus de proficiência. */
    PROFICIENCIA,
    /** Soma no PV máximo. */
    PV,
    /** Soma no PV máximo para cada nível. */
    PV_POR_NIVEL,
    /** Soma no deslocamento, em pés. */
    DESLOCAMENTO,
    /** Metade do dano de um tipo. Alvo: o tipo de dano. */
    RESISTENCIA,
    /** Quantas vezes dá para usar. Alvo: o descanso que devolve os usos (CURTO ou LONGO). */
    USOS_POR_DESCANSO,
    /** Uma magia a mais. Alvo: o código da magia. */
    MAGIA_CONCEDIDA
}
