package br.com.flyrpg.regras.dnd5e;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * O Aumento de Valor de Atributo que a classe dá em certos níveis:
 * +2 em um atributo, ou +1 em dois atributos diferentes. Nenhum passa de 20.
 *
 * @param aumentos quanto cada atributo escolhido ganha
 */
public record AumentoDeAtributo(Map<Atributo, Integer> aumentos) {

    public static final int PONTOS = 2;
    public static final int TETO = 20;

    public AumentoDeAtributo {
        // EnumMap mantém a ordem FOR, DES, CON... e deixa as mensagens de erro sempre iguais
        aumentos = aumentos.isEmpty() ? Map.of() : Collections.unmodifiableMap(new EnumMap<>(aumentos));
    }

    /** +2 em um atributo. */
    public static AumentoDeAtributo doisEm(Atributo atributo) {
        return new AumentoDeAtributo(Map.of(atributo, 2));
    }

    /** +1 em dois atributos. */
    public static AumentoDeAtributo umEmCada(Atributo primeiro, Atributo segundo) {
        if (primeiro == segundo) {
            throw new IllegalArgumentException("+1 em cada precisa de dois atributos diferentes; pra +2 em um só, use doisEm");
        }
        return new AumentoDeAtributo(Map.of(primeiro, 1, segundo, 1));
    }

    /** Os erros de regra deste aumento sobre esses atributos. Lista vazia: está certo. */
    public List<String> conferir(Atributos atuais) {
        List<String> erros = new ArrayList<>();
        int total = 0;
        for (Map.Entry<Atributo, Integer> aumento : aumentos.entrySet()) {
            int pontos = aumento.getValue();
            if (pontos < 1 || pontos > PONTOS) {
                erros.add(aumento.getKey().sigla() + " só pode ganhar +1 ou +2, veio " + pontos);
            }
            total += pontos;
            int resultado = atuais.valor(aumento.getKey()) + pontos;
            if (resultado > TETO) {
                erros.add(aumento.getKey().sigla() + " passaria de " + TETO + " (ficaria " + resultado + ")");
            }
        }
        if (total != PONTOS) {
            erros.add("O aumento distribui exatamente " + PONTOS + " pontos, veio " + total);
        }
        return erros;
    }

    /** Os atributos depois do aumento. Confira antes com {@link #conferir}. */
    public Atributos aplicar(Atributos atuais) {
        Atributos resultado = atuais;
        for (Map.Entry<Atributo, Integer> aumento : aumentos.entrySet()) {
            resultado = resultado.somar(aumento.getKey(), aumento.getValue());
        }
        return resultado;
    }
}
