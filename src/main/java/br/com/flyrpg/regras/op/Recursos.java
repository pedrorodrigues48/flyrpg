package br.com.flyrpg.regras.op;

/** Quanto resta de vida, esforço e sanidade, e se a pessoa está na beira de perder tudo. */
public record Recursos(int pv, int pvTemporarios, int pe, int sanidade, Beira morte, Beira loucura) {

    public record Maximos(int pv, int pe, int sanidade) {
    }

    public Recursos {
        morte = morte == null ? Beira.LONGE : morte;
        loucura = loucura == null ? Beira.LONGE : loucura;
    }

    public static Recursos cheios(Maximos max) {
        return new Recursos(max.pv(), 0, max.pe(), max.sanidade(), Beira.LONGE, Beira.LONGE);
    }

    /** Gasta os temporários primeiro. A 0 PV a pessoa cai, morrendo. */
    public Recursos sofrerDano(int dano) {
        positivo(dano);
        int dosTemporarios = Math.min(pvTemporarios, dano);
        int novo = Math.max(0, pv - (dano - dosTemporarios));
        boolean caiu = novo == 0 && dano > dosTemporarios;
        return new Recursos(novo, pvTemporarios - dosTemporarios, pe, sanidade, caiu ? morte.chegar() : morte, loucura);
    }

    /** Qualquer cura acima de 0 tira de morrendo. Quem morreu não volta com cura. */
    public Recursos curar(int quanto, Maximos max) {
        positivo(quanto);
        if (morte.perdido()) {
            return this;
        }
        int novo = Math.max(pv, Math.min(max.pv(), pv + quanto));
        return new Recursos(novo, pvTemporarios, pe, sanidade, novo > 0 ? morte.sair() : morte, loucura);
    }

    /** Não soma com os que já tem: fica o maior. */
    public Recursos ganharPvTemporarios(int quanto) {
        positivo(quanto);
        return new Recursos(pv, Math.max(pvTemporarios, quanto), pe, sanidade, morte, loucura);
    }

    /** A 0 de Sanidade a pessoa está enlouquecendo. */
    public Recursos perderSanidade(int quanto) {
        positivo(quanto);
        int nova = Math.max(0, sanidade - quanto);
        return new Recursos(pv, pvTemporarios, pe, nova, morte, nova == 0 && quanto > 0 ? loucura.chegar() : loucura);
    }

    public Recursos recuperarSanidade(int quanto, Maximos max) {
        positivo(quanto);
        if (loucura.perdido()) {
            return this;
        }
        int nova = Math.max(sanidade, Math.min(max.sanidade(), sanidade + quanto));
        return new Recursos(pv, pvTemporarios, pe, nova, morte, nova > 0 ? loucura.sair() : loucura);
    }

    public Recursos gastarPe(int quanto) {
        positivo(quanto);
        if (quanto > pe) {
            throw new IllegalArgumentException("Faltam PE: custa " + quanto + " e restam " + pe);
        }
        return new Recursos(pv, pvTemporarios, pe - quanto, sanidade, morte, loucura);
    }

    public Recursos recuperarPe(int quanto, Maximos max) {
        positivo(quanto);
        return new Recursos(pv, pvTemporarios, Math.max(pe, Math.min(max.pe(), pe + quanto)), sanidade, morte, loucura);
    }

    public Recursos comecarTurno() {
        return new Recursos(pv, pvTemporarios, pe, sanidade, morte.comecarTurno(), loucura.comecarTurno());
    }

    /** Alguém passou em Medicina: continua desacordado, mas não morre. */
    public Recursos estabilizar() {
        return new Recursos(pv, pvTemporarios, pe, sanidade, morte.socorrer(), loucura);
    }

    /** Alguém passou em Diplomacia: a mente para de se perder. */
    public Recursos acalmar() {
        return new Recursos(pv, pvTemporarios, pe, sanidade, morte, loucura.socorrer());
    }

    public Recursos acabarACena() {
        return new Recursos(pv, 0, pe, sanidade, morte.acabarACena(), loucura.acabarACena());
    }

    /** Os máximos mudaram. Se subiram, o que resta sobe junto; se baixaram, corta no máximo novo. */
    public Recursos comNovosMaximos(Maximos antes, Maximos agora) {
        return new Recursos(acompanhar(pv, antes.pv(), agora.pv()), pvTemporarios, acompanhar(pe, antes.pe(), agora.pe()),
                acompanhar(sanidade, antes.sanidade(), agora.sanidade()), morte, loucura);
    }

    private static int acompanhar(int atual, int antes, int agora) {
        return atual == 0 ? 0 : Math.max(1, Math.min(agora, atual + Math.max(0, agora - antes)));
    }

    public boolean machucado(Maximos max) {
        return pv * 2 <= max.pv();
    }

    public boolean perturbado(Maximos max) {
        return sanidade * 2 <= max.sanidade();
    }

    private static void positivo(int quanto) {
        if (quanto < 0) {
            throw new IllegalArgumentException("O valor não pode ser negativo");
        }
    }
}
