package br.com.flyrpg.mapa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.springframework.data.domain.Persistable;

/** A grade e a névoa de uma campanha. */
@Entity
@Table(name = "mapa")
public class Mapa implements Persistable<Long> {

    @Id
    @Column(name = "campanha_id")
    private Long campanhaId;

    private int largura;
    private int altura;
    private boolean nevoa;
    @Column(nullable = false)
    private String reveladas = "";
    private int versao;

    @jakarta.persistence.Transient
    private boolean novo;

    protected Mapa() {
    }

    /** O mapa de quem ainda não mexeu em nada. */
    static Mapa padrao(long campanhaId) {
        Mapa mapa = new Mapa();
        mapa.campanhaId = campanhaId;
        mapa.novo = true;
        mapa.guardar(new Nevoa(GradeDoMapa.PADRAO, false, ""));
        return mapa;
    }

    Nevoa nevoa() {
        return new Nevoa(new GradeDoMapa(largura, altura), nevoa, reveladas);
    }

    void guardar(Nevoa nova) {
        this.largura = nova.grade().largura();
        this.altura = nova.grade().altura();
        this.nevoa = nova.ligada();
        this.reveladas = nova.reveladas();
        this.versao++;
    }

    int getVersao() {
        return versao;
    }

    @Override
    public Long getId() {
        return campanhaId;
    }

    @Override
    public boolean isNew() {
        return novo;
    }

    @jakarta.persistence.PostPersist
    void salvo() {
        this.novo = false;
    }
}
