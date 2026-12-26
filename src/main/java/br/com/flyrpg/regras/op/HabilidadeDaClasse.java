package br.com.flyrpg.regras.op;

import java.util.List;

/** O que cada classe faz de único, e melhora nos NEX 25%, 55% e 85%. */
public final class HabilidadeDaClasse {

    public static final String ATAQUE_ESPECIAL = "Ataque Especial";
    public static final String PERITO = "Perito";
    public static final int PERICIAS_DO_PERITO = 2;

    private static final List<Integer> PE = List.of(2, 3, 4, 5);
    private static final List<Integer> BONUS = List.of(5, 10, 15, 20);
    private static final List<String> DADOS = List.of("1d6", "1d8", "1d10", "1d12");

    /** Um jeito de usar: quanto custa e o que dá. */
    public record Uso(int pe, int bonus, String dado) {
    }

    private HabilidadeDaClasse() {
    }

    /** Os jeitos de usar neste passo; vazio para o ocultista, que usa rituais. */
    public static List<Uso> usos(Classe classe, int passo) {
        int grau = Nex.grauDaClasse(passo);
        return switch (classe) {
            case COMBATENTE -> List.of(0, 1, 2, 3).subList(0, grau).stream()
                    .map(i -> new Uso(PE.get(i), BONUS.get(i), null)).toList();
            case ESPECIALISTA -> List.of(0, 1, 2, 3).subList(0, grau).stream()
                    .map(i -> new Uso(PE.get(i), 0, DADOS.get(i))).toList();
            case OCULTISTA -> List.of();
        };
    }

    public static String nome(Classe classe) {
        return switch (classe) {
            case COMBATENTE -> ATAQUE_ESPECIAL;
            case ESPECIALISTA -> PERITO;
            case OCULTISTA -> "Escolhido pelo Outro Lado";
        };
    }

    public static String descricao(Classe classe, int passo) {
        List<Uso> usos = usos(classe, passo);
        return switch (classe) {
            case COMBATENTE -> "Ao atacar, gaste de 2 a " + usos.getLast().pe() + " PE e some até +"
                    + usos.getLast().bonus() + ", dividido como quiser entre o ataque e o dano, de 5 em 5.";
            case ESPECIALISTA -> "Escolha duas perícias, menos Luta e Pontaria. Ao usar uma delas, gaste de 2 a "
                    + usos.getLast().pe() + " PE e some até " + usos.getLast().dado() + ".";
            case OCULTISTA -> "Você aprende e conjura rituais até o " + Nex.circuloMaximo(passo) + "º círculo.";
        };
    }
}
