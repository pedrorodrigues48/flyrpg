package br.com.flyrpg.regras.op;

import java.util.EnumMap;
import java.util.Map;

/** Quanto este agente paga por um ritual, com o que os poderes dele mudam. */
public final class CustoDoRitual {

    private static final int DT_DO_ESPECIALISTA = 2;

    private CustoDoRitual() {
    }

    /** O custo de cada forma que o ritual tem. */
    public static Map<Ritual.Forma, Integer> formas(Ritual ritual, Agente agente) {
        int muda = new Condicoes(agente.condicoes()).peAMais() - desconto(ritual, agente);
        Map<Ritual.Forma, Integer> custos = new EnumMap<>(Ritual.Forma.class);
        for (Ritual.Forma forma : Ritual.Forma.values()) {
            Integer custo = ritual.custo(forma);
            if (custo != null) {
                custos.put(forma, Math.max(0, custo + muda));
            }
        }
        return custos;
    }

    private static int desconto(Ritual ritual, Agente agente) {
        return (escolheu(agente, "ritual-predileto", ritual.codigo()) ? 1 : 0)
                + (escolheu(agente, "mestre-em-elemento", ritual.elemento().name()) ? 1 : 0)
                + (agente.temPoder("tatuagem-ritualistica") && "Pessoal".equals(ritual.alcance()) ? 1 : 0);
    }

    public static int dtAMais(Ritual ritual, Agente agente) {
        return escolheu(agente, "especialista-em-elemento", ritual.elemento().name()) ? DT_DO_ESPECIALISTA : 0;
    }

    private static boolean escolheu(Agente agente, String poder, String oQue) {
        return agente.poderes().stream().anyMatch(p -> p.codigo().equals(poder) && oQue.equals(p.escolha()));
    }
}
