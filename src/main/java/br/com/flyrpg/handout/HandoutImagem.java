package br.com.flyrpg.handout;

import br.com.flyrpg.retrato.Imagem;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** O arquivo de imagem de um handout, guardado à parte. */
@Entity
@Table(name = "handout_imagem")
public class HandoutImagem {

    @Id
    @Column(name = "handout_id")
    private Long handoutId;

    @Column(nullable = false)
    private String tipo;

    @Column(nullable = false)
    private byte[] imagem;

    protected HandoutImagem() {
    }

    HandoutImagem(long handoutId, Imagem imagem) {
        this.handoutId = handoutId;
        trocar(imagem);
    }

    void trocar(Imagem nova) {
        this.tipo = nova.tipo();
        this.imagem = nova.bytes();
    }

    public String getTipo() {
        return tipo;
    }

    public byte[] getImagem() {
        return imagem;
    }
}
