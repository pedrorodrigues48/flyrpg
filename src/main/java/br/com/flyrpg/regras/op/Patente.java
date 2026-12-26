package br.com.flyrpg.regras.op;

import java.util.List;

/** A posição do agente pelos pontos de prestígio: o crédito e quantos itens de cada categoria ele pode pedir. */
public enum Patente {
    RECRUTA("Recruta", 0, "Baixo", 2, 0, 0, 0),
    OPERADOR("Operador", 20, "Médio", 3, 1, 0, 0),
    AGENTE_ESPECIAL("Agente especial", 50, "Médio", 3, 2, 1, 0),
    OFICIAL_DE_OPERACOES("Oficial de operações", 100, "Alto", 3, 3, 2, 1),
    AGENTE_DE_ELITE("Agente de elite", 200, "Ilimitado", 3, 3, 3, 2);

    private final String nome;
    private final int prestigio;
    private final String credito;
    private final List<Integer> porCategoria;

    Patente(String nome, int prestigio, String credito, Integer... porCategoria) {
        this.nome = nome;
        this.prestigio = prestigio;
        this.credito = credito;
        this.porCategoria = List.of(porCategoria);
    }

    public static Patente com(int prestigio) {
        Patente atual = RECRUTA;
        for (Patente p : values()) {
            if (prestigio >= p.prestigio) {
                atual = p;
            }
        }
        return atual;
    }

    public String nome() {
        return nome;
    }

    public int prestigio() {
        return prestigio;
    }

    public String credito() {
        return credito;
    }

    /** Quantos itens das categorias I, II, III e IV. Os de categoria 0 não têm limite. */
    public List<Integer> porCategoria() {
        return porCategoria;
    }
}
