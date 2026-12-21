package br.com.flyrpg.encontro;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Uma linha do encontro: um monstro (do SRD ou da campanha) e quantos deles. */
@Embeddable
public class Criatura {

    @Column(name = "codigo_srd")
    private String codigoSrd;

    @Column(name = "monstro_proprio_id")
    private Long monstroProprioId;

    @Column(nullable = false)
    private int quantidade;

    protected Criatura() {
    }

    public Criatura(String codigoSrd, Long monstroProprioId, int quantidade) {
        this.codigoSrd = codigoSrd;
        this.monstroProprioId = monstroProprioId;
        this.quantidade = quantidade;
    }

    public String getCodigoSrd() {
        return codigoSrd;
    }

    public Long getMonstroProprioId() {
        return monstroProprioId;
    }

    public int getQuantidade() {
        return quantidade;
    }
}
