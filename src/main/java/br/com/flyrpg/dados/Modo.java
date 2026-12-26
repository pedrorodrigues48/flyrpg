package br.com.flyrpg.dados;

/**
 * Regra: com vantagem rola-se o d20 duas vezes e fica o maior;
 * com desvantagem, fica o menor.
 * No OP a expressão já diz quantos d20 rolar ("3d20+5"), e fica um só: o maior ou o menor.
 */
public enum Modo {
    NORMAL,
    VANTAGEM,
    DESVANTAGEM,
    FICA_O_MAIOR,
    FICA_O_MENOR
}
