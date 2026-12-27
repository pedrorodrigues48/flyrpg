package br.com.flyrpg.op;

import br.com.flyrpg.dados.FonteAleatoria;
import java.util.List;

/** Nomes de pessoas para o mestre improvisar. */
public final class GeradoresDoOp {

    /** Os tipos que o mestre pode pedir. */
    public enum Tipo {
        NOME("Nome de pessoa");

        private final String rotulo;

        Tipo(String rotulo) {
            this.rotulo = rotulo;
        }

        public String rotulo() {
            return rotulo;
        }
    }

    private static final List<String> NOME = List.of("Adriana", "Bruno", "Cecília", "Davi", "Edna", "Fábio", "Glória",
            "Heitor", "Ivone", "Jonas", "Kelly", "Leandro", "Marlene", "Nélson", "Odete", "Paulo", "Raquel", "Sérgio",
            "Teresa", "Wagner");
    private static final List<String> SOBRENOME = List.of("Amaral", "Barcelos", "Cordeiro", "Dutra", "Escobar", "Fontoura",
            "Goulart", "Lacerda", "Machado", "Nogueira", "Prates", "Siqueira", "Teixeira", "Vargas");

    private GeradoresDoOp() {
    }

    public static String gerar(Tipo tipo, FonteAleatoria fonte) {
        return switch (tipo) {
            case NOME -> nome(fonte);
        };
    }

    private static String nome(FonteAleatoria fonte) {
        return escolher(NOME, fonte) + " " + escolher(SOBRENOME, fonte);
    }

    private static String escolher(List<String> lista, FonteAleatoria fonte) {
        return lista.get(fonte.rolar(lista.size()) - 1);
    }
}
