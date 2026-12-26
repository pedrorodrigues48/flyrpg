package br.com.flyrpg.encontro;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Uma linha do encontro: um monstro (do SRD ou da campanha) e quantos deles. */
@Embeddable
public class Criatura {

    @Column(name = "codigo_srd")
    private String codigoSrd;

    @Column(name = "conteudo_id")
    private Long conteudoId;

    @Column(nullable = false)
    private int quantidade;

    protected Criatura() {
    }

    public Criatura(String codigoSrd, Long conteudoId, int quantidade) {
        this.codigoSrd = codigoSrd;
        this.conteudoId = conteudoId;
        this.quantidade = quantidade;
    }

    public String getCodigoSrd() {
        return codigoSrd;
    }

    public Long getConteudoId() {
        return conteudoId;
    }

    public int getQuantidade() {
        return quantidade;
    }
}
