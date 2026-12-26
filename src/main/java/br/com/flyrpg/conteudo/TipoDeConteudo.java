package br.com.flyrpg.conteudo;

import br.com.flyrpg.regras.Sistema;

/**
 * O que a tabela conteudo guarda. No D&D, armas, armaduras e itens mágicos são ITEM: a categoria diz qual.
 * Os do OP só guardam o que as pessoas criam: o que já vem pronto fica nos arquivos de resources/op.
 */
public enum TipoDeConteudo {
    RACA(Sistema.DND_5E), CLASSE(Sistema.DND_5E), SUBCLASSE(Sistema.DND_5E), ANTECEDENTE(Sistema.DND_5E),
    MAGIA(Sistema.DND_5E), ITEM(Sistema.DND_5E), MONSTRO(Sistema.DND_5E), TALENTO(Sistema.DND_5E),

    ORIGEM(Sistema.OP), PODER(Sistema.OP), TRILHA(Sistema.OP), RITUAL(Sistema.OP), ARMA(Sistema.OP), EQUIPAMENTO(Sistema.OP),
    AMEACA(Sistema.OP);

    private final Sistema sistema;

    TipoDeConteudo(Sistema sistema) {
        this.sistema = sistema;
    }

    public Sistema sistema() {
        return sistema;
    }
}
