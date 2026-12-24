package br.com.flyrpg.caracteristica;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.io.Serializable;

/** Uma opção escolhida em uma característica. */
@Entity
@Table(name = "escolha_do_personagem")
public class EscolhaGuardada {

    @Embeddable
    public record Chave(@Column(name = "personagem_id") long personagemId,
                        @Column(name = "caracteristica") String caracteristica,
                        @Column(name = "opcao") String opcao) implements Serializable {
    }

    @EmbeddedId
    private Chave chave;

    private int posicao;

    protected EscolhaGuardada() {
    }

    EscolhaGuardada(Chave chave, int posicao) {
        this.chave = chave;
        this.posicao = posicao;
    }

    Chave getChave() {
        return chave;
    }

    void setPosicao(int posicao) {
        this.posicao = posicao;
    }
}
