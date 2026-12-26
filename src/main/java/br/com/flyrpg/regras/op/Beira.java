package br.com.flyrpg.regras.op;

/**
 * Morrendo ou enlouquecendo: três turnos assim na mesma cena e não tem volta.
 *
 * @param turnos   quantos turnos começaram assim nesta cena
 * @param socorros quantas vezes já foi socorrido nesta cena: cada uma deixa a próxima mais difícil
 */
public record Beira(boolean ativa, int turnos, int socorros, boolean perdido) {

    public static final Beira LONGE = new Beira(false, 0, 0, false);
    public static final int TURNOS_ATE_O_FIM = 3;
    private static final int DT_DO_SOCORRO = 20;

    Beira chegar() {
        return perdido ? this : new Beira(true, turnos, socorros, false);
    }

    Beira sair() {
        return perdido ? this : new Beira(false, turnos, socorros, false);
    }

    Beira comecarTurno() {
        return ativa && !perdido ? new Beira(true, turnos + 1, socorros, turnos + 1 >= TURNOS_ATE_O_FIM) : this;
    }

    Beira socorrer() {
        return perdido ? this : new Beira(false, turnos, socorros + 1, false);
    }

    Beira acabarACena() {
        return perdido ? this : new Beira(ativa, 0, 0, false);
    }

    /** A dificuldade de quem tenta socorrer agora. */
    public int dtDoSocorro() {
        return DT_DO_SOCORRO + AConferir.DT_A_CADA_SOCORRO * socorros;
    }
}
