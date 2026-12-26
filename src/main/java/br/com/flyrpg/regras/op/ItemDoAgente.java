package br.com.flyrpg.regras.op;

import java.util.List;

public record ItemDoAgente(String codigo, String nome, Tipo tipo, int categoria, int espacos, String descricao,
                           List<Efeito> efeitos) {

    public enum Tipo { PROTECAO_LEVE, PROTECAO_PESADA, ESCUDO, MUNICAO, ACESSORIO, EXPLOSIVO, OPERACIONAL, PARANORMAL }

    /** Vestimenta e utensílio ajudam numa perícia que a pessoa escolhe. */
    public static final int BONUS_DO_ACESSORIO = 2;

    public ItemDoAgente {
        efeitos = efeitos == null ? List.of() : List.copyOf(efeitos);
    }

    public boolean ajudaNumaPericia() {
        return codigo.equals("vestimenta") || codigo.equals("utensilio");
    }
}
