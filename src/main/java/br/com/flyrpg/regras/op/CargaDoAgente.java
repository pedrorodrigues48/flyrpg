package br.com.flyrpg.regras.op;

/** Os espaços do inventário. Até o dobro do limite dá para levar, mas sobrecarregado. */
public record CargaDoAgente(int usada, int limite, int maximo, boolean sobrecarregado, boolean passouDoMaximo) {

    private static final int POR_PONTO_DE_FORCA = 5;
    private static final int SEM_FORCA = 2;
    /** Metros a menos de deslocamento. */
    public static final int DESLOCAMENTO_DA_SOBRECARGA = 3;

    public static CargaDoAgente de(int usada, int forca, int aMais) {
        int limite = (forca <= 0 ? SEM_FORCA : forca * POR_PONTO_DE_FORCA) + aMais;
        return new CargaDoAgente(usada, limite, limite * 2, usada > limite, usada > limite * 2);
    }
}
