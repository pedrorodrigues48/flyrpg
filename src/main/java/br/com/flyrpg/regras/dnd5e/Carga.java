package br.com.flyrpg.regras.dnd5e;

/**
 * Quanto o personagem carrega e o que isso faz com ele. Pesos em libras, como o SRD.
 *
 * @param pesoEmLibras        tudo o que carrega (itens + moedas)
 * @param capacidadeEmLibras  FOR × 15 (vezes o tamanho)
 * @param limiteDeEmpurrar    FOR × 30: o máximo que empurra, arrasta ou levanta
 */
public record Carga(double pesoEmLibras, double capacidadeEmLibras, double limiteDeEmpurrar,
                    EstadoDeCarga estado) {

    public static final int CAPACIDADE_POR_FORCA = 15;
    public static final int EMPURRAR_POR_FORCA = 30;
    public static final int SOBRECARGA_POR_FORCA = 5;
    public static final int MUITA_SOBRECARGA_POR_FORCA = 10;

    /**
     * @param regraVariante usa a regra variante de sobrecarga do SRD (FOR × 5 e FOR × 10).
     *                      Sem ela, até a capacidade não muda nada.
     */
    public static Carga de(int forca, Tamanho tamanho, double pesoEmLibras, boolean regraVariante) {
        if (pesoEmLibras < 0) {
            throw new IllegalArgumentException("Peso não pode ser negativo");
        }
        double multiplicador = tamanho.multiplicadorDeCarga();
        double capacidade = forca * CAPACIDADE_POR_FORCA * multiplicador;
        double empurrar = forca * EMPURRAR_POR_FORCA * multiplicador;

        // "Mais que": quem carrega exatamente o limite ainda está dentro dele
        EstadoDeCarga estado;
        if (pesoEmLibras > empurrar) {
            estado = EstadoDeCarga.PESADO_DEMAIS;
        } else if (pesoEmLibras > capacidade) {
            estado = EstadoDeCarga.ACIMA_DA_CAPACIDADE;
        } else if (regraVariante && pesoEmLibras > forca * MUITA_SOBRECARGA_POR_FORCA * multiplicador) {
            estado = EstadoDeCarga.MUITO_SOBRECARREGADO;
        } else if (regraVariante && pesoEmLibras > forca * SOBRECARGA_POR_FORCA * multiplicador) {
            estado = EstadoDeCarga.SOBRECARREGADO;
        } else {
            estado = EstadoDeCarga.LIVRE;
        }
        return new Carga(pesoEmLibras, capacidade, empurrar, estado);
    }

    /** O deslocamento (em pés) depois da carga. */
    public int deslocamentoCom(int deslocamentoBase) {
        return switch (estado) {
            case LIVRE -> deslocamentoBase;
            case SOBRECARREGADO -> Math.max(0, deslocamentoBase - 10);
            case MUITO_SOBRECARREGADO -> Math.max(0, deslocamentoBase - 20);
            case ACIMA_DA_CAPACIDADE -> Math.min(deslocamentoBase, 5);
            case PESADO_DEMAIS -> 0;
        };
    }

    /** Desvantagem em testes de FOR, DES e CON, ataques e salvaguardas. */
    public boolean desvantagem() {
        return estado == EstadoDeCarga.MUITO_SOBRECARREGADO;
    }

    /** Quanto ainda cabe antes de passar da capacidade (0 se já passou). */
    public double cabeAinda() {
        return Math.max(0, capacidadeEmLibras - pesoEmLibras);
    }
}
