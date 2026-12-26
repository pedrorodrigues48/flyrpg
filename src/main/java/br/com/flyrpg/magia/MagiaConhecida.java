package br.com.flyrpg.magia;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.io.Serializable;

/** Uma linha de magia_do_personagem: um truque ou uma magia preparada/conhecida. */
@Entity
@Table(name = "magia_do_personagem")
public class MagiaConhecida {

    /** Cada classe tem a própria lista: a mesma magia pode estar em duas, mas não duas vezes na mesma. */
    @Embeddable
    public record Chave(@Column(name = "personagem_id") long personagemId, @Column(name = "classe") String classe,
                        @Column(name = "magia") String magia)
            implements Serializable {
    }

    @EmbeddedId
    private Chave chave;

    private boolean truque;

    protected MagiaConhecida() {
    }

    MagiaConhecida(long personagemId, String classe, String magia, boolean truque) {
        this.chave = new Chave(personagemId, classe, magia);
        this.truque = truque;
    }

    String getClasse() {
        return chave.classe();
    }

    String getMagia() {
        return chave.magia();
    }

    boolean isTruque() {
        return truque;
    }
}
