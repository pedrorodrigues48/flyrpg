package br.com.flyrpg.regras.op;

import java.util.Set;

/** O descanso entre as cenas. Cada pessoa faz até duas ações, uma vez cada. */
public final class Interludio {

    public static final int MAXIMO_DE_ACOES = 2;

    public enum Acao {
        DORMIR("Dormir", "Recupera PV e PE."),
        RELAXAR("Relaxar", "Recupera Sanidade, mais ainda se outros relaxam junto.");

        private final String nome;
        private final String descricao;

        Acao(String nome, String descricao) {
            this.nome = nome;
            this.descricao = descricao;
        }

        public String nome() {
            return nome;
        }

        public String descricao() {
            return descricao;
        }
    }

    public enum Conforto {
        PRECARIO("Precário", 0.5),
        NORMAL("Normal", 1),
        CONFORTAVEL("Confortável", 2),
        LUXUOSO("Luxuoso", 3);

        private final String nome;
        private final double vezes;

        Conforto(String nome, double vezes) {
            this.nome = nome;
            this.vezes = vezes;
        }

        public String nome() {
            return nome;
        }
    }

    private Interludio() {
    }

    /** O limite de PE vezes o conforto do lugar, arredondado para baixo. */
    public static int recupera(int limiteDePe, Conforto conforto) {
        return (int) Math.floor(limiteDePe * conforto.vezes);
    }

    /** @param relaxando quantas pessoas relaxam juntas, contando esta */
    public static Recursos descansar(Recursos antes, Recursos.Maximos max, int limiteDePe, Set<Acao> acoes,
                                     Conforto conforto, int relaxando) {
        int quanto = recupera(limiteDePe, conforto);
        Recursos depois = antes.acabarACena();
        if (acoes.contains(Acao.DORMIR)) {
            depois = depois.curar(quanto, max).recuperarPe(quanto, max);
        }
        if (acoes.contains(Acao.RELAXAR)) {
            depois = depois.recuperarSanidade(quanto + Math.max(1, relaxando), max);
        }
        return depois;
    }
}
