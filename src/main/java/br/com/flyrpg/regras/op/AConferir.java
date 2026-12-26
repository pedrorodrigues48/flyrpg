package br.com.flyrpg.regras.op;

import java.util.List;

/**
 * Os números que só uma fonte pública confirma, ou em que as fontes discordam. Ficam todos aqui para trocar num
 * lugar só. Cada um tem a sua linha "a conferir" em docs/op-regras.md.
 */
public final class AConferir {

    /** Sobrecarregado: o que perde na Defesa. */
    public static final int DEFESA_DA_SOBRECARGA = 5;
    /** Sobrecarregado: o que perde nas perícias que sofrem com carga. */
    public static final int PERICIA_DA_SOBRECARGA = 5;
    /** Proteção pesada: o que perde nas perícias que sofrem com carga. */
    public static final int PERICIA_DA_PROTECAO_PESADA = 5;
    /** Usar proteção sem saber: dados a menos nos testes de Força e Agilidade. */
    public static final int DADOS_DA_PROTECAO_SEM_TREINO = 2;
    public static final String DANO_DESARMADO = "1d3";
    /** Quanto a dificuldade de socorrer sobe a cada vez na mesma cena. */
    public static final int DT_A_CADA_SOCORRO = 5;

    /** Quantas casas de lado cada tamanho ocupa no mapa, do minúsculo ao colossal. */
    static final List<Integer> CASAS_POR_TAMANHO = List.of(1, 1, 1, 2, 3, 6);

    private AConferir() {
    }
}
