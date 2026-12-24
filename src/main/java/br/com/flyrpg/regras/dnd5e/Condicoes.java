package br.com.flyrpg.regras.dnd5e;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import br.com.flyrpg.dados.Modo;

/**
 * As condições em que o personagem está agora, e o que elas fazem com ele. Imutável.
 *
 * @param marcadas as condições aplicadas (Incapacitado pode vir de outras, veja {@link #tem})
 * @param exaustao nível de exaustão, de 0 a 6
 */
public record Condicoes(Set<Condicao> marcadas, int exaustao) {

    public static final int EXAUSTAO_MAXIMA = 6;
    public static final Condicoes NENHUMA = new Condicoes(Set.of(), 0);

    public Condicoes {
        marcadas = marcadas.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(marcadas));
        if (exaustao < 0 || exaustao > EXAUSTAO_MAXIMA) {
            throw new IllegalArgumentException("Exaustão vai de 0 a " + EXAUSTAO_MAXIMA + ", veio " + exaustao);
        }
    }

    /** Aplica a condição. Quem fica inconsciente também cai: e continua caído ao acordar. */
    public Condicoes aplicar(Condicao condicao) {
        EnumSet<Condicao> novas = copia();
        novas.add(condicao);
        if (condicao == Condicao.INCONSCIENTE) {
            novas.add(Condicao.CAIDO);
        }
        return new Condicoes(novas, exaustao);
    }

    public Condicoes remover(Condicao condicao) {
        EnumSet<Condicao> novas = copia();
        novas.remove(condicao);
        return new Condicoes(novas, exaustao);
    }

    public Condicoes comExaustao(int nivel) {
        return new Condicoes(marcadas, nivel);
    }

    /** Um nível a menos, sem passar de 0 (o descanso longo faz isso). */
    public Condicoes menosUmaExaustao() {
        return comExaustao(Math.max(0, exaustao - 1));
    }

    /** Se a condição vale agora, aplicada direto ou por consequência (Paralisado → Incapacitado). */
    public boolean tem(Condicao condicao) {
        if (marcadas.contains(condicao)) {
            return true;
        }
        return condicao == Condicao.INCAPACITADO && marcadas.stream().anyMatch(Condicao::incapacita);
    }

    /** Não pode agir nem reagir. Também derruba a concentração. */
    public boolean incapacitado() {
        return tem(Condicao.INCAPACITADO);
    }

    /** Exaustão 6. */
    public boolean morto() {
        return exaustao == EXAUSTAO_MAXIMA;
    }

    /** Deslocamento depois das condições. Exaustão 2 corta pela metade; exaustão 5 zera. */
    public int deslocamentoCom(int deslocamentoBase) {
        if (exaustao >= 5 || marcadas.stream().anyMatch(Condicao::zeraDeslocamento)) {
            return 0;
        }
        return exaustao >= 2 ? deslocamentoBase / 2 : deslocamentoBase;
    }

    /** PV máximo depois da exaustão: no nível 4, cai pela metade. */
    public int pvMaximoCom(int pvMaximo) {
        return exaustao >= 4 ? pvMaximo / 2 : pvMaximo;
    }

    /** Como o personagem rola os próprios ataques. */
    public Modo modoDeAtaque() {
        return combinar(vantagemNoAtaque(), desvantagemNoAtaque());
    }

    public boolean vantagemNoAtaque() {
        return tem(Condicao.INVISIVEL);
    }

    public boolean desvantagemNoAtaque() {
        return algumaDe(Condicao.CEGO, Condicao.AMEDRONTADO, Condicao.ENVENENADO,
                Condicao.CAIDO, Condicao.CONTIDO) || exaustao >= 3;
    }

    /** Como o personagem rola testes de atributo (e de perícia). */
    public Modo modoDeTeste() {
        boolean desvantagem = algumaDe(Condicao.AMEDRONTADO, Condicao.ENVENENADO) || exaustao >= 1;
        return combinar(false, desvantagem);
    }

    public boolean falhaAutomaticaNaSalvaguarda(Atributo atributo) {
        boolean forcaOuDestreza = atributo == Atributo.FORCA || atributo == Atributo.DESTREZA;
        return forcaOuDestreza && marcadas.stream().anyMatch(Condicao::falhaEmForcaEDestreza);
    }

    public Modo modoDeSalvaguarda(Atributo atributo) {
        boolean desvantagem = exaustao >= 3 || (atributo == Atributo.DESTREZA && tem(Condicao.CONTIDO));
        return combinar(false, desvantagem);
    }

    /**
     * Como os inimigos rolam ataques contra o personagem.
     *
     * @param aAte1Metro5 o atacante está a até 1,5 m (5 pés): importa pra quem está caído
     */
    public Modo modoDosAtaquesContra(boolean aAte1Metro5) {
        boolean vantagem = algumaDe(Condicao.CEGO, Condicao.CONTIDO, Condicao.ATORDOADO,
                Condicao.PARALISADO, Condicao.PETRIFICADO, Condicao.INCONSCIENTE)
                || (tem(Condicao.CAIDO) && aAte1Metro5);
        boolean desvantagem = tem(Condicao.INVISIVEL) || (tem(Condicao.CAIDO) && !aAte1Metro5);
        return combinar(vantagem, desvantagem);
    }

    /** Acerto a até 1,5 m em quem está Paralisado ou Inconsciente é crítico. */
    public boolean acertoDePertoViraCritico() {
        return algumaDe(Condicao.PARALISADO, Condicao.INCONSCIENTE);
    }

    /** Regra do 5e: vantagem e desvantagem juntas se anulam, não importa quantas de cada. */
    public static Modo combinar(boolean vantagem, boolean desvantagem) {
        if (vantagem == desvantagem) {
            return Modo.NORMAL;
        }
        return vantagem ? Modo.VANTAGEM : Modo.DESVANTAGEM;
    }

    private boolean algumaDe(Condicao... condicoes) {
        return List.of(condicoes).stream().anyMatch(this::tem);
    }

    private EnumSet<Condicao> copia() {
        return marcadas.isEmpty() ? EnumSet.noneOf(Condicao.class) : EnumSet.copyOf(marcadas);
    }
}
