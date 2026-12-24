package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.dados.ExpressaoDeDados;

/**
 * As contas com expressões de dano: "1d8" com +3 vira "1d8+3", e no crítico "2d8+3".
 * Um dano pode ser um número só, sem dado (a zarabatana causa 1).
 */
public final class Dano {

    private Dano() {
    }

    /** @throws IllegalArgumentException se não dá para rolar */
    public static void conferir(String dano) {
        if (!fixo(dano)) {
            ExpressaoDeDados.ler(dano);
        }
    }

    /** Se é um número só, sem nada para rolar. */
    public static boolean fixo(String dano) {
        return dano.matches("-?\\d{1,4}");
    }

    public static String somar(String dano, int bonus) {
        return fixo(dano) ? String.valueOf(Integer.parseInt(dano) + bonus) : ExpressaoDeDados.ler(dano).somando(bonus).toString();
    }

    /** Regra: no acerto crítico rolam-se todos os dados de dano duas vezes; o bônus não dobra. */
    public static String critico(String dano) {
        return fixo(dano) ? dano : ExpressaoDeDados.ler(dano).dobrandoOsDados().toString();
    }

    /** Mais alguns dados iguais ao primeiro (o Crítico Brutal do Bárbaro, por exemplo). */
    public static String comMaisDados(String dano, int quantos) {
        return fixo(dano) || quantos == 0 ? dano : ExpressaoDeDados.ler(dano).comMaisDados(quantos).toString();
    }
}
