package br.com.flyrpg.regras.op;

import java.util.ArrayList;
import java.util.List;

/** O NEX em passos: 1 é 5%, 2 é 10%... e 20 é 99%. */
public final class Nex {

    public static final int ULTIMO_PASSO = 20;

    /** O que o agente escolhe ao chegar num passo. */
    public enum Ganho {
        TRILHA("Habilidade de trilha"),
        PODER("Poder"),
        ATRIBUTO("Mais 1 num atributo"),
        GRAU("Perícias sobem de grau"),
        VERSATILIDADE("Versatilidade: um poder, ou o começo de outra trilha"),
        CLASSE("A habilidade da classe melhora");

        private final String nome;

        Ganho(String nome) {
            this.nome = nome;
        }

        public String nome() {
            return nome;
        }
    }

    private Nex() {
    }

    public static int porcento(int passo) {
        return passo >= ULTIMO_PASSO ? 99 : passo * 5;
    }

    public static int passo(int porcento) {
        return porcento >= 99 ? ULTIMO_PASSO : Math.max(1, porcento / 5);
    }

    /** Quantos PE dá para gastar num turno, e também a parte do NEX nas DTs. */
    public static int limiteDePe(int passo) {
        return passo;
    }

    /** O custo mínimo de uma habilidade pode passar do limite: é o que deixa usar o Ataque Especial já no 5%. */
    public static boolean podeGastar(int pe, int custoMinimo, int limite) {
        return pe <= limite || pe <= custoMinimo;
    }

    public static List<Ganho> ganhosDo(int passo) {
        int nex = porcento(passo);
        List<Ganho> ganhos = new ArrayList<>();
        switch (nex) {
            case 10, 40, 65, 99 -> ganhos.add(Ganho.TRILHA);
            case 15, 30, 45, 60, 75, 90 -> ganhos.add(Ganho.PODER);
            case 20, 80, 95 -> ganhos.add(Ganho.ATRIBUTO);
            case 50 -> {
                ganhos.add(Ganho.ATRIBUTO);
                ganhos.add(Ganho.VERSATILIDADE);
            }
            case 35, 70 -> ganhos.add(Ganho.GRAU);
            case 25, 55, 85 -> ganhos.add(Ganho.CLASSE);
            default -> {
                // No 5% está tudo na criação
            }
        }
        return ganhos;
    }

    /** O grau em que a habilidade da classe está: 1 no começo, depois 2, 3 e 4. */
    public static int grauDaClasse(int passo) {
        int nex = porcento(passo);
        return nex >= 85 ? 4 : nex >= 55 ? 3 : nex >= 25 ? 2 : 1;
    }

    /** O maior círculo que um ocultista conjura. É o mesmo ritmo da habilidade das outras classes. */
    public static int circuloMaximo(int passo) {
        return grauDaClasse(passo);
    }
}
