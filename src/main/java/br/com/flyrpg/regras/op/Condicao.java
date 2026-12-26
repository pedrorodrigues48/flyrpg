package br.com.flyrpg.regras.op;

import java.util.List;

/** O que cada condição tira e quais vêm junto com ela. */
public enum Condicao {
    ABALADO("Abalado", "Perde um dado em todo teste."),
    AGARRADO("Agarrado", "Preso por alguém: só ataca com armas leves."),
    ALQUEBRADO("Alquebrado", "Habilidades e rituais custam 1 PE a mais."),
    APAVORADO("Apavorado", "Perde dois dados nas perícias e foge do que assusta."),
    ASFIXIADO("Asfixiado", "Aguenta tantas rodadas sem ar quanto o Vigor. Depois, Fortitude para não desmaiar."),
    ATORDOADO("Atordoado", "Não age."),
    CAIDO("Caído", "Perde dois dados corpo a corpo. Fica mais fácil de acertar de perto e mais difícil de longe."),
    CEGO("Cego", "Perde dois dados nos testes de Agilidade e Força, e não enxerga os alvos."),
    CONFUSO("Confuso", "No começo do turno, um d6 decide o que faz."),
    DEBILITADO("Debilitado", "Perde dois dados nos testes de Agilidade, Força e Vigor."),
    DESPREVENIDO("Desprevenido", "Defesa menor, e perde um dado em Reflexos."),
    DOENTE("Doente", "Depende da doença."),
    EM_CHAMAS("Em chamas", "Sofre 1d6 de fogo no começo do turno, até apagar com uma ação padrão."),
    ENJOADO("Enjoado", "Só uma ação por rodada, padrão ou de movimento."),
    ENREDADO("Enredado", "Preso em algo: lento, vulnerável, e perde um dado nos ataques."),
    ENVENENADO("Envenenado", "Depende do veneno."),
    ESMORECIDO("Esmorecido", "Perde dois dados nos testes de Intelecto e Presença."),
    EXAUSTO("Exausto", "Debilitado, lento e vulnerável."),
    FASCINADO("Fascinado", "Só presta atenção numa coisa: perde dois dados em Percepção."),
    FATIGADO("Fatigado", "Fraco e vulnerável."),
    FRACO("Fraco", "Perde um dado nos testes de Agilidade, Força e Vigor."),
    FRUSTRADO("Frustrado", "Perde um dado nos testes de Intelecto e Presença."),
    IMOVEL("Imóvel", "Não sai do lugar."),
    INCONSCIENTE("Inconsciente", "Não age nem reage, e fica indefeso."),
    INDEFESO("Indefeso", "Defesa muito menor, e falha em Reflexos."),
    LENTO("Lento", "Metade do deslocamento, sem correr."),
    OFUSCADO("Ofuscado", "Perde um dado nos ataques e em Percepção."),
    PARALISADO("Paralisado", "Imóvel e indefeso: só age com a mente."),
    PASMO("Pasmo", "Não age."),
    PETRIFICADO("Petrificado", "Virou pedra: inconsciente, com resistência a dano 10."),
    SANGRANDO("Sangrando", "No começo do turno, Vigor (DT 20) ou perde 1d6 PV. Alguém estanca com uma ação completa e Medicina (DT 20)."),
    SURDO("Surdo", "Não ouve, e perde dois dados em Iniciativa."),
    SURPREENDIDO("Surpreendido", "Desprevenido e sem agir."),
    VULNERAVEL("Vulnerável", "Defesa um pouco menor.");

    private final String nome;
    private final String descricao;

    Condicao(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
    }

    public String nome() {
        return nome;
    }

    public String descricao() {
        return descricao;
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
