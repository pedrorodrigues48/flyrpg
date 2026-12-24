package br.com.flyrpg.regras.dnd5e;

/** Tudo o que um conteúdo (item, talento, raça...) pode mudar nos números da ficha. A lista é fechada. */
public enum TipoDeEfeito {
    /** Soma em um atributo, que assim não passa de 20. Alvo: o atributo. */
    ATRIBUTO,
    /** O atributo passa a ser este valor, se for menor. Alvo: o atributo. */
    ATRIBUTO_MINIMO,
    /** Soma em um atributo que pode chegar a 24 (Campeão Primitivo). Alvo: o atributo. */
    ATRIBUTO_ATE_24,
    /** Dá proficiência em uma perícia. Alvo: a perícia. */
    PROFICIENCIA_EM_PERICIA,
    /** Dá proficiência em uma salvaguarda, ou em todas se não tiver alvo. Alvo: o atributo. */
    PROFICIENCIA_EM_SALVAGUARDA,
    /**
     * Metade da proficiência nos testes em que ela não entra. Sem alvo, vale para todos e arredonda para baixo;
     * com um atributo de alvo, só para os testes dele, e arredonda para cima.
     */
    MEIA_PROFICIENCIA,
    /** Soma o modificador de um atributo a todas as salvaguardas, no mínimo +1. Alvo: o atributo. */
    SALVAGUARDAS_COM_ATRIBUTO,
    /** O ataque com arma é crítico a partir deste número no d20. */
    CRITICO,
    /** O ataque da segunda mão soma o modificador do atributo ao dano. */
    MODIFICADOR_NA_SEGUNDA_MAO,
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
