package br.com.flyrpg.regras.op;

import java.util.Collection;
import java.util.EnumSet;
import java.util.Set;

/** As condições marcadas num agente ou numa ameaça. Efeitos iguais não somam: vale o mais forte. */
public record Condicoes(Set<Condicao> marcadas) {

    public static final Condicoes NENHUMA = new Condicoes(Set.of());

    public Condicoes {
        marcadas = Set.copyOf(marcadas);
    }

    public static Condicoes de(Collection<Condicao> marcadas) {
        return new Condicoes(Set.copyOf(marcadas));
    }

    /** Receber de novo uma que piora troca pela pior. */
    public Condicoes aplicar(Condicao nova) {
        EnumSet<Condicao> todas = copia();
        todas.remove(nova);
        todas.add(viraAoReceber(nova));
        return new Condicoes(todas);
    }

    /** A que fica marcada depois de receber esta. */
    public Condicao viraAoReceber(Condicao nova) {
        return marcadas.contains(nova) && nova.piora() != null ? nova.piora() : nova;
    }

    public Condicoes remover(Condicao qual) {
        EnumSet<Condicao> todas = copia();
        todas.remove(qual);
        return new Condicoes(todas);
    }

    /** As marcadas com as que elas trazem: exausto também é debilitado, lento e vulnerável. */
    public Set<Condicao> comAsQueVemJunto() {
        EnumSet<Condicao> todas = EnumSet.noneOf(Condicao.class);
        marcadas.forEach(c -> juntar(c, todas));
        return todas;
    }

    private static void juntar(Condicao condicao, Set<Condicao> todas) {
        if (todas.add(condicao)) {
            condicao.traz().forEach(c -> juntar(c, todas));
        }
    }

    public boolean tem(Condicao condicao) {
        return comAsQueVemJunto().contains(condicao);
    }

    /** Quanto tira da Defesa. */
    public int defesa() {
        return comAsQueVemJunto().stream().mapToInt(Condicao::defesa).max().orElse(0);
    }

    /** Quantos dados perde num teste de perícia. */
    public int dadosAMenosEm(Pericia pericia) {
        int medo = tem(Condicao.APAVORADO) ? 2 : 0;
        int daPericia = switch (pericia) {
            case REFLEXOS -> tem(Condicao.DESPREVENIDO) ? 1 : 0;
            case PERCEPCAO -> tem(Condicao.FASCINADO) ? 2 : tem(Condicao.OFUSCADO) ? 1 : 0;
            case INICIATIVA -> tem(Condicao.SURDO) ? 2 : 0;
            default -> 0;
        };
        return Math.max(Math.max(medo, daPericia), dadosAMenosEm(pericia.atributo()));
    }

    /** Quantos dados perde num teste só do atributo. O apavorado só atrapalha as perícias. */
    public int dadosAMenosEm(Atributo atributo) {
        boolean mental = atributo == Atributo.INTELECTO || atributo == Atributo.PRESENCA;
        int doCorpo = mental ? 0 : tem(Condicao.DEBILITADO) ? 2 : tem(Condicao.FRACO) ? 1 : 0;
        int daMente = !mental ? 0 : tem(Condicao.ESMORECIDO) ? 2 : tem(Condicao.FRUSTRADO) ? 1 : 0;
        int cego = tem(Condicao.CEGO) && (atributo == Atributo.AGILIDADE || atributo == Atributo.FORCA) ? 2 : 0;
        return Math.max(Math.max(doCorpo, daMente), Math.max(cego, tem(Condicao.ABALADO) ? 1 : 0));
    }

    /** Quantos dados perde num ataque, que é um teste de Luta ou de Pontaria. */
    public int dadosAMenosNoAtaque(Pericia pericia, boolean corpoACorpo) {
        int doAtaque = corpoACorpo && tem(Condicao.CAIDO) ? 2
                : tem(Condicao.AGARRADO) || tem(Condicao.ENREDADO) || tem(Condicao.OFUSCADO) ? 1 : 0;
        return Math.max(doAtaque, dadosAMenosEm(pericia));
    }

    public double deslocamento(double metros) {
        if (tem(Condicao.IMOVEL)) {
            return 0;
        }
        if (tem(Condicao.CAIDO)) {
            return Math.min(metros, 1.5);
        }
        return tem(Condicao.LENTO) ? Math.floor(metros / 2 / 1.5) * 1.5 : metros;
    }

    /** O que uma habilidade ou um ritual custa a mais. */
    public int peAMais() {
        return tem(Condicao.ALQUEBRADO) ? 1 : 0;
    }

    public int resistenciaADano() {
        return tem(Condicao.PETRIFICADO) ? 10 : 0;
    }

    public boolean naoAge() {
        return tem(Condicao.ATORDOADO) || tem(Condicao.INCONSCIENTE) || tem(Condicao.PASMO) || tem(Condicao.SURPREENDIDO);
    }

    private EnumSet<Condicao> copia() {
        return marcadas.isEmpty() ? EnumSet.noneOf(Condicao.class) : EnumSet.copyOf(marcadas);
    }
}
