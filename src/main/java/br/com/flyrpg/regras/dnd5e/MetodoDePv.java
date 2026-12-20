package br.com.flyrpg.regras.dnd5e;

/** Como o personagem ganha PV ao subir de nível. */
public enum MetodoDePv {
    /** O valor fixo do SRD: metade do dado de vida + 1 (d8 dá 5, d10 dá 6). */
    MEDIA,
    /** Rola o dado de vida. */
    ROLAGEM;

    /** A média fixa do SRD pra esse dado de vida. */
    public static int mediaDo(int dadoDeVida) {
        return dadoDeVida / 2 + 1;
    }
}
