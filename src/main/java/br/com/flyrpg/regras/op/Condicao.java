package br.com.flyrpg.regras.op;

import java.util.List;

/** O que cada condição tira e quais vêm junto com ela. */
public enum Condicao {
    ABALADO("Abalado"),
    AGARRADO("Agarrado"),
    ALQUEBRADO("Alquebrado"),
    APAVORADO("Apavorado"),
    ASFIXIADO("Asfixiado"),
    ATORDOADO("Atordoado"),
    CAIDO("Caído"),
    CEGO("Cego"),
    CONFUSO("Confuso"),
    DEBILITADO("Debilitado"),
    DESPREVENIDO("Desprevenido"),
    DOENTE("Doente"),
    EM_CHAMAS("Em chamas"),
    ENJOADO("Enjoado"),
    ENREDADO("Enredado"),
    ENVENENADO("Envenenado"),
    ESMORECIDO("Esmorecido"),
    EXAUSTO("Exausto"),
    FASCINADO("Fascinado"),
    FATIGADO("Fatigado"),
    FRACO("Fraco"),
    FRUSTRADO("Frustrado"),
    IMOVEL("Imóvel"),
    INCONSCIENTE("Inconsciente"),
    INDEFESO("Indefeso"),
    LENTO("Lento"),
    OFUSCADO("Ofuscado"),
    PARALISADO("Paralisado"),
    PASMO("Pasmo"),
    PETRIFICADO("Petrificado"),
    SANGRANDO("Sangrando"),
    SURDO("Surdo"),
    SURPREENDIDO("Surpreendido"),
    VULNERAVEL("Vulnerável");

    private final String nome;

    Condicao(String nome) {
        this.nome = nome;
    }

    public String nome() {
        return nome;
    }

    /** As que esta traz junto. */
    List<Condicao> traz() {
        return switch (this) {
            case AGARRADO -> List.of(DESPREVENIDO, IMOVEL);
            case ATORDOADO, SURPREENDIDO, INDEFESO -> List.of(DESPREVENIDO);
            case CEGO -> List.of(DESPREVENIDO, LENTO);
            case ENREDADO -> List.of(LENTO, VULNERAVEL);
            case EXAUSTO -> List.of(DEBILITADO, LENTO, VULNERAVEL);
            case FATIGADO -> List.of(FRACO, VULNERAVEL);
            case INCONSCIENTE -> List.of(INDEFESO);
            case PARALISADO -> List.of(IMOVEL, INDEFESO);
            case PETRIFICADO -> List.of(INCONSCIENTE);
            default -> List.of();
        };
    }

    /** No que se transforma quando a pessoa recebe a mesma de novo; null se não piora. */
    Condicao piora() {
        return switch (this) {
            case ABALADO -> APAVORADO;
            case FRACO -> DEBILITADO;
            case DEBILITADO, EXAUSTO -> INCONSCIENTE;
            case FATIGADO -> EXAUSTO;
            case FRUSTRADO -> ESMORECIDO;
            default -> null;
        };
    }

    /** Quanto tira da Defesa. */
    int defesa() {
        return switch (this) {
            case INDEFESO -> 10;
            case DESPREVENIDO -> 5;
            case VULNERAVEL -> 2;
            default -> 0;
        };
    }
}
