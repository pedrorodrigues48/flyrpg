package br.com.flyrpg.regras.dnd5e;

import java.util.List;
import java.util.Set;

/** Quanto do dano rolado chega nos PV do alvo, com a salvaguarda e as defesas dele. */
public final class DanoNoAlvo {

    private DanoNoAlvo() {
    }

    /** @param tipo null quando o dano não diz o tipo: aí só vale a defesa contra tudo */
    public record Parcela(int valor, TipoDeDano tipo) {
        public Parcela {
            if (valor < 0) {
                throw new IllegalArgumentException("O dano não pode ser negativo");
            }
        }
    }

    /** @param defesas as que valeram, para a mesa entender a conta */
    public record Aplicada(int valor, TipoDeDano tipo, int sofrido, Set<Defesa.Tipo> defesas) {
    }

    /**
     * Regras, na ordem do 5e: primeiro a metade de quem passou na salvaguarda, depois a resistência (metade)
     * e por último a vulnerabilidade (dobro). Imunidade zera. Duas resistências ao mesmo dano contam uma vez só.
     * Toda divisão arredonda para baixo.
     */
    public static List<Aplicada> calcular(List<Parcela> danos, boolean metade, List<Defesa> defesas,
                                          Set<Defesa.Qualidade> golpe) {
        return danos.stream().map(p -> {
            Set<Defesa.Tipo> valem = defesas.stream().filter(d -> vale(d, p.tipo(), golpe)).map(Defesa::tipo)
                    .collect(java.util.stream.Collectors.toCollection(() -> java.util.EnumSet.noneOf(Defesa.Tipo.class)));
            int sofrido = metade ? p.valor() / 2 : p.valor();
            if (valem.contains(Defesa.Tipo.IMUNE)) {
                return new Aplicada(p.valor(), p.tipo(), 0, Set.of(Defesa.Tipo.IMUNE));
            }
            if (valem.contains(Defesa.Tipo.RESISTENTE)) {
                sofrido /= 2;
            }
            if (valem.contains(Defesa.Tipo.VULNERAVEL)) {
                sofrido *= 2;
            }
            return new Aplicada(p.valor(), p.tipo(), sofrido, valem);
        }).toList();
    }

    private static boolean vale(Defesa defesa, TipoDeDano tipo, Set<Defesa.Qualidade> golpe) {
        return tipo == null
                ? defesa.quando() == Defesa.Quando.SEMPRE && defesa.danos().size() == TipoDeDano.values().length
                : defesa.vale(tipo, golpe);
    }
}
