package br.com.flyrpg.regras.dnd5e;

/** O quanto o peso carregado atrapalha. */
public enum EstadoDeCarga {
    /** Dentro do limite. */
    LIVRE,
    /** Regra variante: mais que FOR × 5 lb. Perde 3 m (10 pés) de deslocamento. */
    SOBRECARREGADO,
    /** Regra variante: mais que FOR × 10 lb. Perde 6 m (20 pés) e tem desvantagem em testes de FOR, DES e CON, ataques e salvaguardas. */
    MUITO_SOBRECARREGADO,
    /** Mais que a capacidade (FOR × 15 lb): só consegue empurrar ou arrastar, a 1,5 m (5 pés). */
    ACIMA_DA_CAPACIDADE,
    /** Mais que FOR × 30 lb: não consegue nem arrastar. */
    PESADO_DEMAIS
}
