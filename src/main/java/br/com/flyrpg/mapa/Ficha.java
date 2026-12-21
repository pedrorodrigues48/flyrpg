package br.com.flyrpg.mapa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Uma ficha no mapa: o personagem de alguém ou uma marca do mestre (monstro, NPC, objeto). */
@Entity
@Table(name = "mapa_ficha")
public class Ficha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campanha_id", nullable = false, updatable = false)
    private long campanhaId;

    @Column(updatable = false)
    private String nome;

    @Column(name = "personagem_id", updatable = false)
    private Long personagemId;

    @Column(nullable = false)
    private int x;

    @Column(nullable = false)
    private int y;

    protected Ficha() {
    }

    Ficha(long campanhaId, String nome, Long personagemId, int x, int y) {
        GradeDoMapa.conferir(x, y);
        this.campanhaId = campanhaId;
        this.nome = nome;
        this.personagemId = personagemId;
        this.x = x;
        this.y = y;
    }

    void mover(int x, int y) {
        GradeDoMapa.conferir(x, y);
        this.x = x;
        this.y = y;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public Long getPersonagemId() {
        return personagemId;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
