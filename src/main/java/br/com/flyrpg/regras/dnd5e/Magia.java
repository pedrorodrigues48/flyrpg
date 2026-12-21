package br.com.flyrpg.regras.dnd5e;

import java.util.Set;

/**
 * Uma magia, com o que as regras de conjuração precisam saber.
 * Descrição, alcance e componentes ficam pro compêndio (Etapa D).
 *
 * @param circulo      0 = truque; 1 a 9 = círculo da magia
 * @param concentracao precisa manter concentração enquanto dura
 * @param ritual       pode ser conjurada como ritual (10 minutos a mais, sem gastar espaço)
 * @param classes      códigos das classes que têm essa magia na lista
 */
public record Magia(String codigo, String nome, int circulo, EscolaDeMagia escola,
                    boolean concentracao, boolean ritual, Set<String> classes) {

    public Magia {
        if (circulo < 0 || circulo > TabelaDeEspacos.CIRCULO_MAXIMO) {
            throw new IllegalArgumentException("Círculo precisa estar entre 0 e 9: " + codigo);
        }
        classes = Set.copyOf(classes);
    }

    public boolean truque() {
        return circulo == 0;
    }

    public boolean daClasse(String codigoDaClasse) {
        return classes.contains(codigoDaClasse);
    }
}
