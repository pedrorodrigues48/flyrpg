package br.com.flyrpg.regras.dnd5e;

import java.util.ArrayList;
import java.util.List;

/**
 * Regra: na compra de pontos há 27 pontos; cada atributo vai de 8 a 15.
 * Custo: 8=0, 9=1, 10=2, 11=3, 12=4, 13=5, 14=7, 15=9.
 */
public final class CompraDePontos {

    public static final int PONTOS = 27;
    public static final int VALOR_MINIMO = 8;
    public static final int VALOR_MAXIMO = 15;

    private static final int[] CUSTO = {0, 1, 2, 3, 4, 5, 7, 9};

    private CompraDePontos() {
    }

    public static int custo(int valor) {
        if (valor < VALOR_MINIMO || valor > VALOR_MAXIMO) {
            throw new IllegalArgumentException(
                    "Na compra de pontos cada valor vai de 8 a 15, veio " + valor);
        }
        return CUSTO[valor - VALOR_MINIMO];
    }

    /** Devolve os erros encontrados (lista vazia = tudo certo). */
    public static List<String> conferir(Atributos atributos) {
        List<String> erros = new ArrayList<>();
        int gastos = 0;
        for (Atributo atributo : Atributo.values()) {
            int valor = atributos.valor(atributo);
            if (valor < VALOR_MINIMO || valor > VALOR_MAXIMO) {
                erros.add(atributo.sigla() + " " + valor + ": na compra de pontos cada valor vai de 8 a 15");
            } else {
                gastos += custo(valor);
            }
        }
        if (erros.isEmpty() && gastos > PONTOS) {
            erros.add("Gastou " + gastos + " pontos, o máximo é " + PONTOS);
        }
        return erros;
    }

    public static int pontosGastos(Atributos atributos) {
        int gastos = 0;
        for (Atributo atributo : Atributo.values()) {
            gastos += custo(atributos.valor(atributo));
        }
        return gastos;
    }
}
