package br.com.flyrpg.regras.op;

import java.util.List;

/**
 * Um ritual.
 *
 * @param discente   PE a mais pela forma discente; null se o ritual não tem
 * @param verdadeiro PE a mais pela forma verdadeira; null se o ritual não tem
 */
public record Ritual(String codigo, String nome, Elemento elemento, int circulo, String execucao, String alcance,
                     String alvo, String duracao, String resistencia, DanoDoRitual dano, Integer discente,
                     Integer verdadeiro, String descricao) {

    private static final List<Integer> CUSTO_POR_CIRCULO = List.of(1, 3, 6, 10);
    public static final int ULTIMO_CIRCULO = 4;

    public record DanoDoRitual(String dados, String tipo) {
    }

    public enum Forma { PADRAO, DISCENTE, VERDADEIRO }

    public static int custoDoCirculo(int circulo) {
        return CUSTO_POR_CIRCULO.get(circulo - 1);
    }

    /** Quantos PE custa nesta forma; null se o ritual não tem a forma. */
    public Integer custo(Forma forma) {
        Integer aMais = switch (forma) {
            case PADRAO -> Integer.valueOf(0);
            case DISCENTE -> discente;
            case VERDADEIRO -> verdadeiro;
        };
        return aMais == null ? null : custoDoCirculo(circulo) + aMais;
    }

    /** A DT do teste de Ocultismo que segura o preço do paranormal. */
    public static int dtDoPreco(int peGasto) {
        return 20 + peGasto;
    }

    /** Falhou no teste, perde Sanidade igual ao PE gasto. Os de Medo cobram sempre. */
    public int sanidadePerdida(int peGasto, boolean passou) {
        return passou && elemento != Elemento.MEDO ? 0 : peGasto;
    }
}
