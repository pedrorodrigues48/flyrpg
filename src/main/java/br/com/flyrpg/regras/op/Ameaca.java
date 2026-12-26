package br.com.flyrpg.regras.op;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Uma criatura ou pessoa do lado do mestre. Quem cria escreve todos os números: o FlyRPG não traz nenhuma pronta.
 *
 * @param vd           o valor de dificuldade
 * @param elemento     null no que não é paranormal
 * @param deslocamento em metros
 * @param pericias     o bônus nas que ela treina; os dados vêm do atributo
 */
public record Ameaca(String codigo, String nome, int vd, Tamanho tamanho, Tipo tipo, Elemento elemento, int defesa, int pv,
                     double deslocamento, Atributos atributos, Map<Pericia, Integer> pericias, List<DefesaDaAmeaca> defesas,
                     Presenca presenca, List<AcaoDaAmeaca> acoes, String descricao) {

    public enum Tamanho {
        MINUSCULO("Minúsculo"), PEQUENO("Pequeno"), MEDIO("Médio"), GRANDE("Grande"), ENORME("Enorme"), COLOSSAL("Colossal");

        private final String nome;

        Tamanho(String nome) {
            this.nome = nome;
        }

        public String nome() {
            return nome;
        }

        /** De lado, no mapa. */
        public int casas() {
            return AConferir.CASAS_POR_TAMANHO.get(ordinal());
        }
    }

    public enum Tipo {
        CRIATURA("Criatura"), PESSOA("Pessoa"), ANIMAL("Animal");

        private final String nome;

        Tipo(String nome) {
            this.nome = nome;
        }

        public String nome() {
            return nome;
        }
    }

    /**
     * O que ela aguenta ou teme.
     *
     * @param valor quanto a resistência tira do dano; não conta nas outras
     */
    public record DefesaDaAmeaca(Classe classe, Set<DanoDoOp> danos, int valor) {

        /** A vulnerabilidade só avisa: quanto o dano aumenta fica com o mestre. */
        public enum Classe { RESISTENTE, IMUNE, VULNERAVEL }

        public DefesaDaAmeaca {
            danos = danos == null ? Set.of() : Set.copyOf(danos);
        }
    }

    /**
     * O susto de ver a criatura: um teste de Vontade, ou o dano na Sanidade.
     *
     * @param nexImune a partir de que NEX a pessoa não se abala mais; null se ninguém escapa
     */
    public record Presenca(int dt, String dano, Integer nexImune) {
    }

    /**
     * Uma ação ou uma habilidade.
     *
     * @param ataque null se não é um ataque
     * @param dano   null se não causa dano
     */
    public record AcaoDaAmeaca(String nome, String execucao, Ataque ataque, String dano, DanoDoOp tipoDeDano, String descricao) {
    }

    /** @param margem a partir de que número no d20 é crítico */
    public record Ataque(int dados, int bonus, int margem, int multiplicador, String alcance) {

        /** Sem alcance escrito, é corpo a corpo. */
        public Teste teste(Condicoes condicoes, int dadosAMais) {
            boolean corpoACorpo = alcance == null || alcance.isBlank();
            return Teste.de(dados, dadosAMais - condicoes.dadosAMenosNoAtaque(corpoACorpo ? Pericia.LUTA : Pericia.PONTARIA,
                    corpoACorpo), bonus);
        }
    }

    public Ameaca {
        pericias = pericias == null ? Map.of() : Map.copyOf(pericias);
        defesas = defesas == null ? List.of() : List.copyOf(defesas);
        acoes = acoes == null ? List.of() : List.copyOf(acoes);
    }

    public Teste teste(Pericia pericia) {
        return teste(pericia, Condicoes.NENHUMA);
    }

    public Teste teste(Pericia pericia, Condicoes condicoes) {
        return Teste.de(atributos.de(pericia.atributo()), -condicoes.dadosAMenosEm(pericia), pericias.getOrDefault(pericia, 0));
    }

    /** Quanto passa depois do que ela aguenta; sem saber o tipo, passa tudo. */
    public int danoQuePassa(int dano, DanoDoOp tipo) {
        if (tipo == null) {
            return dano;
        }
        List<DefesaDaAmeaca> contra = defesas.stream().filter(d -> d.danos().contains(tipo)).toList();
        if (contra.stream().anyMatch(d -> d.classe() == DefesaDaAmeaca.Classe.IMUNE)) {
            return 0;
        }
        int resiste = contra.stream().filter(d -> d.classe() == DefesaDaAmeaca.Classe.RESISTENTE)
                .mapToInt(DefesaDaAmeaca::valor).max().orElse(0);
        return Math.max(0, dano - resiste);
    }
}
