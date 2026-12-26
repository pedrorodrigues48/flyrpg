package br.com.flyrpg.regras.dnd5e;

import java.util.EnumSet;
import java.util.Set;

/**
 * Como uma criatura recebe certos tipos de dano.
 *
 * @param quando de que golpes ela se defende: "SO_NAO_MAGICO" não vale contra uma arma mágica
 */
public record Defesa(Tipo tipo, Set<TipoDeDano> danos, Quando quando) {

    public enum Tipo { VULNERAVEL, RESISTENTE, IMUNE }

    /** O que o golpe tem de especial. */
    public enum Qualidade { MAGICO, PRATA, ADAMANTE, DE_MAGIA, DE_CRIATURA_BOA }

    public enum Quando {
        SEMPRE,
        SO_NAO_MAGICO,
        SO_NAO_MAGICO_NEM_DE_PRATA,
        SO_NAO_MAGICO_NEM_DE_ADAMANTE,
        /** Só contra magias (o Arquimago). */
        SO_DE_MAGIA,
        /** Só contra arma mágica na mão de quem é bom (o Rakshasa). */
        SO_MAGICO_DE_CRIATURA_BOA;

        boolean vale(Set<Qualidade> golpe) {
            boolean deMagia = golpe.contains(Qualidade.DE_MAGIA);
            boolean magico = deMagia || golpe.contains(Qualidade.MAGICO);
            return switch (this) {
                case SEMPRE -> true;
                case SO_NAO_MAGICO -> !magico;
                case SO_NAO_MAGICO_NEM_DE_PRATA -> !magico && !golpe.contains(Qualidade.PRATA);
                case SO_NAO_MAGICO_NEM_DE_ADAMANTE -> !magico && !golpe.contains(Qualidade.ADAMANTE);
                case SO_DE_MAGIA -> deMagia;
                case SO_MAGICO_DE_CRIATURA_BOA ->
                        golpe.contains(Qualidade.MAGICO) && golpe.contains(Qualidade.DE_CRIATURA_BOA);
            };
        }
    }

    public Defesa {
        if (tipo == null) {
            throw new IllegalArgumentException("Diga se é resistência, imunidade ou vulnerabilidade");
        }
        if (danos == null || danos.isEmpty()) {
            throw new IllegalArgumentException("Escolha pelo menos um tipo de dano para a defesa");
        }
        danos = java.util.Collections.unmodifiableSet(EnumSet.copyOf(danos)); // em ordem, para gravar sempre igual
        quando = quando == null ? Quando.SEMPRE : quando;
    }

    /** Contra todo dano, de qualquer golpe. */
    public static Defesa contraTudo(Tipo tipo) {
        return new Defesa(tipo, EnumSet.allOf(TipoDeDano.class), Quando.SEMPRE);
    }

    public boolean vale(TipoDeDano dano, Set<Qualidade> golpe) {
        return danos.contains(dano) && quando.vale(golpe);
    }
}
