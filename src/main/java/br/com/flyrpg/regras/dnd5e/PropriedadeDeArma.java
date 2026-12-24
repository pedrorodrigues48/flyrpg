package br.com.flyrpg.regras.dnd5e;

/** As propriedades de arma do SRD 5.1. */
public enum PropriedadeDeArma {
    /** Usa Força ou Destreza, a que for melhor. */
    ACUIDADE("Acuidade"),
    /** Alcança 1,5 m a mais. */
    ALCANCE("Alcance"),
    ARREMESSO("Arremesso"),
    DUAS_MAOS("Duas mãos"),
    /** Tem uma regra só dela, em texto. */
    ESPECIAL("Especial"),
    /** Serve para lutar com duas armas. */
    LEVE("Leve"),
    MUNICAO("Munição"),
    /** Criaturas Pequenas atacam com desvantagem. */
    PESADA("Pesada"),
    /** Um disparo por ação, não importa quantos ataques a pessoa tenha. */
    RECARGA("Recarga"),
    /** Causa mais dano com as duas mãos. */
    VERSATIL("Versátil");

    private final String nome;

    PropriedadeDeArma(String nome) {
        this.nome = nome;
    }

    public String nome() {
        return nome;
    }
}
