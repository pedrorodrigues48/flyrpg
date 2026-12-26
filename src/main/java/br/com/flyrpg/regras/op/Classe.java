package br.com.flyrpg.regras.op;

import java.util.List;
import java.util.Set;

/** As três classes, com o que começam e o que ganham a cada passo de NEX. */
public enum Classe {
    COMBATENTE("Combatente", 20, 4, 2, 12, 3, 1, 2,
            List.of(Set.of(Pericia.LUTA, Pericia.PONTARIA), Set.of(Pericia.FORTITUDE, Pericia.REFLEXOS)),
            Set.of(Proficiencia.ARMAS_SIMPLES, Proficiencia.ARMAS_TATICAS, Proficiencia.PROTECOES_LEVES),
            "Vai para a frente. Mais vida, mais armas e o Ataque Especial."),
    ESPECIALISTA("Especialista", 16, 3, 3, 16, 4, 7, 5, List.of(),
            Set.of(Proficiencia.ARMAS_SIMPLES, Proficiencia.PROTECOES_LEVES),
            "Resolve com técnica. Muitas perícias e dados a mais nas que domina."),
    OCULTISTA("Ocultista", 12, 2, 4, 20, 5, 3, 3,
            List.of(Set.of(Pericia.OCULTISMO), Set.of(Pericia.VONTADE)),
            Set.of(Proficiencia.ARMAS_SIMPLES),
            "Usa o paranormal contra ele mesmo. Rituais, esforço e a mente mais firme.");

    private final String nome;
    private final int pv;
    private final int pvPorNex;
    private final int pe;
    private final int sanidade;
    private final int sanidadePorNex;
    private final int periciasLivres;
    private final int grausPorAumento;
    private final List<Set<Pericia>> periciasDaClasse;
    private final Set<Proficiencia> proficiencias;
    private final String descricao;

    Classe(String nome, int pv, int pvPorNex, int pe, int sanidade, int sanidadePorNex, int periciasLivres,
           int grausPorAumento, List<Set<Pericia>> periciasDaClasse, Set<Proficiencia> proficiencias, String descricao) {
        this.nome = nome;
        this.pv = pv;
        this.pvPorNex = pvPorNex;
        this.pe = pe;
        this.sanidade = sanidade;
        this.sanidadePorNex = sanidadePorNex;
        this.periciasLivres = periciasLivres;
        this.grausPorAumento = grausPorAumento;
        this.periciasDaClasse = periciasDaClasse;
        this.proficiencias = proficiencias;
        this.descricao = descricao;
    }

    public String nome() {
        return nome;
    }

    /** Sem contar o Vigor, que soma a cada passo. */
    public int pvNoPasso(int passo) {
        return pv + pvPorNex * (passo - 1);
    }

    /** O mesmo valor no começo e a cada passo, sem contar a Presença. */
    public int peNoPasso(int passo) {
        return pe * passo;
    }

    public int sanidadeInicial() {
        return sanidade;
    }

    public int sanidadePorNex() {
        return sanidadePorNex;
    }

    /** Cada conjunto é uma escolha: fica uma perícia dele. */
    public List<Set<Pericia>> periciasDaClasse() {
        return periciasDaClasse;
    }

    /** Quantas perícias quaisquer escolhe na criação, além das da classe e das duas da origem. */
    public int periciasLivres(int intelecto) {
        return periciasLivres + intelecto;
    }

    /** Quantas perícias sobem de grau nos NEX 35% e 70%. */
    public int grausPorAumento(int intelecto) {
        return grausPorAumento + intelecto;
    }

    public Set<Proficiencia> proficiencias() {
        return proficiencias;
    }

    public String descricao() {
        return descricao;
    }
}
