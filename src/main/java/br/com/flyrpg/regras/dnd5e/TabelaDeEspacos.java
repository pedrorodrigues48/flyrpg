package br.com.flyrpg.regras.dnd5e;

import java.util.Map;
import java.util.TreeMap;

/**
 * Quantos espaços de magia de cada círculo a classe tem em cada nível (tabelas do SRD).
 */
public final class TabelaDeEspacos {

    public static final int CIRCULO_MAXIMO = 9;

    /** Conjurador completo. Linha = nível 1 a 20; coluna = círculo 1 a 9. */
    private static final int[][] COMPLETO = {
            {2},
            {3},
            {4, 2},
            {4, 3},
            {4, 3, 2},
            {4, 3, 3},
            {4, 3, 3, 1},
            {4, 3, 3, 2},
            {4, 3, 3, 3, 1},
            {4, 3, 3, 3, 2},
            {4, 3, 3, 3, 2, 1},
            {4, 3, 3, 3, 2, 1},
            {4, 3, 3, 3, 2, 1, 1},
            {4, 3, 3, 3, 2, 1, 1},
            {4, 3, 3, 3, 2, 1, 1, 1},
            {4, 3, 3, 3, 2, 1, 1, 1},
            {4, 3, 3, 3, 2, 1, 1, 1, 1},
            {4, 3, 3, 3, 3, 1, 1, 1, 1},
            {4, 3, 3, 3, 3, 2, 1, 1, 1},
            {4, 3, 3, 3, 3, 2, 2, 1, 1},
    };

    /** Magia de Pacto do Bruxo: {quantidade de espaços, círculo deles}, por nível. */
    private static final int[][] PACTO = {
            {1, 1}, {2, 1}, {2, 2}, {2, 2}, {2, 3}, {2, 3}, {2, 4}, {2, 4}, {2, 5}, {2, 5},
            {3, 5}, {3, 5}, {3, 5}, {3, 5}, {3, 5}, {3, 5}, {4, 5}, {4, 5}, {4, 5}, {4, 5},
    };

    private TabelaDeEspacos() {
    }

    /** Círculo → quantidade de espaços. Só aparecem os círculos que a classe tem. */
    public static Map<Integer, Integer> maximos(TipoDeConjurador tipo, int nivel) {
        if (nivel < 1 || nivel > Experiencia.NIVEL_MAXIMO) {
            throw new IllegalArgumentException("Nível precisa estar entre 1 e " + Experiencia.NIVEL_MAXIMO + ", veio " + nivel);
        }
        return switch (tipo) {
            case COMPLETO -> linhaCompleta(nivel);
            // Paladino e Patrulheiro não conjuram no nível 1; depois, é a tabela cheia na metade do nível
            case MEIO -> nivel == 1 ? Map.of() : linhaCompleta((nivel + 1) / 2);
            case PACTO -> Map.of(PACTO[nivel - 1][1], PACTO[nivel - 1][0]);
        };
    }

    private static Map<Integer, Integer> linhaCompleta(int nivel) {
        Map<Integer, Integer> espacos = new TreeMap<>();
        int[] linha = COMPLETO[nivel - 1];
        for (int circulo = 1; circulo <= linha.length; circulo++) {
            espacos.put(circulo, linha[circulo - 1]);
        }
        return Map.copyOf(espacos);
    }
}
