package br.com.flyrpg.regras.dnd5e;

public enum Tamanho {
    PEQUENO,
    MEDIO;

    /**
     * Quanto o tamanho multiplica a capacidade de carga. No SRD, Pequeno e Médio carregam igual;
     * só Miúdo (metade) e Grande ou maior (dobro) mudam, e nenhuma raça jogável do SRD é assim.
     */
    public double multiplicadorDeCarga() {
        return 1.0;
    }
}
