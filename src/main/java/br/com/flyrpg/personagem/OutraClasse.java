package br.com.flyrpg.personagem;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Uma classe que veio depois da primeira. */
@Embeddable
class OutraClasse {

    @Column(nullable = false)
    private String classe;

    private int nivel;

    private String subclasse;

    @Column(name = "dados_de_vida_gastos")
    private int dadosDeVidaGastos;

    protected OutraClasse() {
    }

    OutraClasse(String classe, int nivel) {
        this.classe = classe;
        this.nivel = nivel;
    }

    String getClasse() {
        return classe;
    }

    int getNivel() {
        return nivel;
    }

    void setNivel(int nivel) {
        this.nivel = nivel;
        this.dadosDeVidaGastos = Math.min(dadosDeVidaGastos, nivel);
    }

    String getSubclasse() {
        return subclasse;
    }

    void setSubclasse(String subclasse) {
        this.subclasse = subclasse;
    }

    int getDadosDeVidaGastos() {
        return dadosDeVidaGastos;
    }

    void setDadosDeVidaGastos(int dadosDeVidaGastos) {
        this.dadosDeVidaGastos = dadosDeVidaGastos;
    }
}
