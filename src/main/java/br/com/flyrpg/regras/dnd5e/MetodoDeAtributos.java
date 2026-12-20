package br.com.flyrpg.regras.dnd5e;

/** Os três jeitos de gerar os atributos na criação. */
public enum MetodoDeAtributos {
    /** Distribuir 15, 14, 13, 12, 10 e 8. */
    VALORES_PADRAO,
    /** Gastar 27 pontos, cada valor entre 8 e 15. */
    COMPRA_DE_PONTOS,
    /** Rolar 4d6 seis vezes, descartando o menor dado de cada. */
    ROLAGEM
}
