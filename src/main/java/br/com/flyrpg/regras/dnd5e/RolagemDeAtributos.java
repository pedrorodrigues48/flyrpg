package br.com.flyrpg.regras.dnd5e;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import br.com.flyrpg.dados.FonteAleatoria;

/** Regra: rola-se 4d6 seis vezes; em cada rolagem descarta-se o menor dado. */
public final class RolagemDeAtributos {

    /** Uma das seis rolagens: os quatro dados, o descartado e o valor final. */
    public record ValorRolado(List<Integer> dados, int descartado, int valor) {
        public ValorRolado {
            dados = List.copyOf(dados);
        }
    }

    private RolagemDeAtributos() {
    }

    public static List<ValorRolado> rolar(FonteAleatoria fonte) {
        List<ValorRolado> valores = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            valores.add(rolarUm(fonte));
        }
        return valores;
    }

    static ValorRolado rolarUm(FonteAleatoria fonte) {
        List<Integer> dados = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            dados.add(fonte.rolar(6));
        }
        int menor = Collections.min(dados);
        int soma = dados.stream().mapToInt(Integer::intValue).sum();
        return new ValorRolado(dados, menor, soma - menor);
    }

    /** Só os seis números finais, pra distribuir. */
    public static List<Integer> valores(List<ValorRolado> rolados) {
        return rolados.stream().map(ValorRolado::valor).toList();
    }
}
