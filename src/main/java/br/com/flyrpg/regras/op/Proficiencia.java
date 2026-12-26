package br.com.flyrpg.regras.op;

/** O que o agente sabe usar sem perder dados. */
public enum Proficiencia {
    ARMAS_SIMPLES("armas simples"),
    ARMAS_TATICAS("armas táticas"),
    ARMAS_TATICAS_DE_FOGO("armas táticas de fogo"),
    ARMAS_TATICAS_SEM_FOGO("armas táticas corpo a corpo e de disparo"),
    ARMAS_PESADAS("armas pesadas"),
    PROTECOES_LEVES("proteções leves"),
    PROTECOES_PESADAS("proteções pesadas");

    private final String nome;

    Proficiencia(String nome) {
        this.nome = nome;
    }

    public String nome() {
        return nome;
    }
}
