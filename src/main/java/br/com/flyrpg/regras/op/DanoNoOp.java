package br.com.flyrpg.regras.op;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntBiFunction;

/** Quanto de um golpe chega em cada alvo. */
public final class DanoNoOp {

    /** @param tipo null se não importa */
    public record Parcela(int valor, DanoDoOp tipo) {
    }

    /**
     * @param valor   o que veio, já pela metade se for o caso
     * @param sofrido o que passou
     */
    public record Sofrido(DanoDoOp tipo, int valor, int sofrido) {

        /** O dano mental de um agente sai da Sanidade, não dos PV. */
        public boolean naSanidade() {
            return tipo == DanoDoOp.MENTAL;
        }
    }

    private DanoNoOp() {
    }

    /** Numa ameaça: resistência e imunidade a cada tipo, e a resistência das condições. */
    public static List<Sofrido> naAmeaca(List<Parcela> golpe, boolean metade, Ameaca ameaca, Condicoes condicoes) {
        return calcular(golpe, metade, condicoes.resistenciaADano(), ameaca::danoQuePassa);
    }

    /** Num agente: a resistência a dano não segura o mental. */
    public static List<Sofrido> noAgente(List<Parcela> golpe, boolean metade, int resistencia) {
        return calcular(golpe, metade, resistencia, (valor, tipo) -> valor);
    }

    /** O mesmo tipo em duas parcelas é um dano só: a resistência desconta uma vez. */
    private static List<Sofrido> calcular(List<Parcela> golpe, boolean metade, int resistencia, ToIntBiFunction<Integer, DanoDoOp> passa) {
        Map<DanoDoOp, Integer> porTipo = new LinkedHashMap<>();
        golpe.forEach(p -> porTipo.merge(p.tipo(), p.valor(), Integer::sum));
        List<Sofrido> lista = new ArrayList<>();
        porTipo.forEach((tipo, soma) -> {
            int valor = metade ? soma / 2 : soma;
            if (tipo == DanoDoOp.PERDA_DE_VIDA) {
                lista.add(new Sofrido(tipo, valor, valor));
                return;
            }
            int depois = passa.applyAsInt(valor, tipo);
            lista.add(new Sofrido(tipo, valor, tipo == DanoDoOp.MENTAL ? depois
                    : Math.max(0, Math.min(depois, valor - resistencia))));
        });
        return lista;
    }
}
