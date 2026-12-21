package br.com.flyrpg.regras.dnd5e;

/** As condições do SRD 5.1. A exaustão, que tem níveis, fica em {@link Condicoes}. */
public enum Condicao {
    AGARRADO("Agarrado"),
    AMEDRONTADO("Amedrontado"),
    ATORDOADO("Atordoado"),
    CAIDO("Caído"),
    CEGO("Cego"),
    CONTIDO("Contido"),
    ENFEITICADO("Enfeitiçado"),
    ENVENENADO("Envenenado"),
    INCAPACITADO("Incapacitado"),
    INCONSCIENTE("Inconsciente"),
    INVISIVEL("Invisível"),
    PARALISADO("Paralisado"),
    PETRIFICADO("Petrificado"),
    SURDO("Surdo");

    private final String nome;

    Condicao(String nome) {
        this.nome = nome;
    }

    public String nome() {
        return nome;
    }

    /** Atordoado, Paralisado, Petrificado e Inconsciente já incluem Incapacitado. */
    public boolean incapacita() {
        return switch (this) {
            case INCAPACITADO, ATORDOADO, PARALISADO, PETRIFICADO, INCONSCIENTE -> true;
            default -> false;
        };
    }

    /** Não consegue se mover: deslocamento 0. */
    public boolean zeraDeslocamento() {
        return switch (this) {
            case AGARRADO, CONTIDO, ATORDOADO, PARALISADO, PETRIFICADO, INCONSCIENTE -> true;
            default -> false;
        };
    }

    /** Falha automaticamente nas salvaguardas de FOR e DES. */
    public boolean falhaEmForcaEDestreza() {
        return switch (this) {
            case ATORDOADO, PARALISADO, PETRIFICADO, INCONSCIENTE -> true;
            default -> false;
        };
    }
}
