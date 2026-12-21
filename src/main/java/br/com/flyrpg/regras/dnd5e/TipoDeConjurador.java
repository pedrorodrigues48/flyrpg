package br.com.flyrpg.regras.dnd5e;

/** Como a classe ganha espaços de magia. */
public enum TipoDeConjurador {
    /** Bardo, Clérigo, Druida, Feiticeiro, Mago: a tabela cheia. */
    COMPLETO,
    /** Paladino, Patrulheiro: a tabela cheia na metade do nível, a partir do nível 2. */
    MEIO,
    /** Bruxo: poucos espaços, todos do mesmo círculo, que voltam no descanso curto. */
    PACTO
}
