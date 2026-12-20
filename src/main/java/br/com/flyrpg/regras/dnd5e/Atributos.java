package br.com.flyrpg.regras.dnd5e;

/**
 * Os seis valores de atributo de um personagem.
 * É imutável: mudar um valor devolve um Atributos novo.
 */
public record Atributos(int forca, int destreza, int constituicao,
                        int inteligencia, int sabedoria, int carisma) {

    public Atributos {
        validar(Atributo.FORCA, forca);
        validar(Atributo.DESTREZA, destreza);
        validar(Atributo.CONSTITUICAO, constituicao);
        validar(Atributo.INTELIGENCIA, inteligencia);
        validar(Atributo.SABEDORIA, sabedoria);
        validar(Atributo.CARISMA, carisma);
    }

    public int valor(Atributo atributo) {
        return switch (atributo) {
            case FORCA -> forca;
            case DESTREZA -> destreza;
            case CONSTITUICAO -> constituicao;
            case INTELIGENCIA -> inteligencia;
            case SABEDORIA -> sabedoria;
            case CARISMA -> carisma;
        };
    }

    public int modificador(Atributo atributo) {
        return Modificadores.de(valor(atributo));
    }

    /** Devolve uma cópia com um atributo trocado. */
    public Atributos com(Atributo atributo, int novoValor) {
        return new Atributos(
                atributo == Atributo.FORCA ? novoValor : forca,
                atributo == Atributo.DESTREZA ? novoValor : destreza,
                atributo == Atributo.CONSTITUICAO ? novoValor : constituicao,
                atributo == Atributo.INTELIGENCIA ? novoValor : inteligencia,
                atributo == Atributo.SABEDORIA ? novoValor : sabedoria,
                atributo == Atributo.CARISMA ? novoValor : carisma);
    }

    /** Devolve uma cópia com um bônus somado (ex.: +2 de raça). */
    public Atributos somar(Atributo atributo, int bonus) {
        return com(atributo, valor(atributo) + bonus);
    }

    private static void validar(Atributo atributo, int valor) {
        if (valor < Modificadores.VALOR_MINIMO || valor > Modificadores.VALOR_MAXIMO) {
            throw new IllegalArgumentException(
                    atributo.sigla() + " deve ficar entre 1 e 30, veio " + valor);
        }
    }
}
