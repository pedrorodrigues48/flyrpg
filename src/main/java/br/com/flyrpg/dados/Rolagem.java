package br.com.flyrpg.dados;

import java.util.List;

/**
 * O resultado de uma rolagem: cada dado que caiu, quais foram descartados
 * (por vantagem ou desvantagem) e o total.
 */
public record Rolagem(String expressao, Modo modo, List<DadoRolado> dados, int bonus, int total) {

    /** Um dado que caiu na mesa. */
    public record DadoRolado(int faces, int valor, int sinal, boolean descartado) {
    }

    public Rolagem {
        dados = List.copyOf(dados);
    }

    /** Regra: tirar 20 no d20 que valeu é um 20 natural (acerto crítico no ataque). */
    public boolean vinteNatural() {
        return d20QueValeu() == 20;
    }

    /** Regra: tirar 1 no d20 que valeu é um 1 natural (o ataque erra sempre). */
    public boolean umNatural() {
        return d20QueValeu() == 1;
    }

    private int d20QueValeu() {
        List<DadoRolado> d20s = dados.stream()
                .filter(d -> d.faces() == 20 && !d.descartado())
                .toList();
        return d20s.size() == 1 ? d20s.get(0).valor() : 0;
    }
}
