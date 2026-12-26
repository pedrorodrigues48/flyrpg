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

    /** O monstro do combate; o nome e o PV vêm de lá. */
    @Column(name = "combatente_id", updatable = false)
    private Long combatenteId;

    /** Em casas de lado. */
    @Column(nullable = false, updatable = false)
    private int tamanho = 1;

    @Column(nullable = false)
    private int x;

    @Column(nullable = false)
    private int y;

    protected Ficha() {
    }

    Ficha(long campanhaId, String nome, Long personagemId, Long combatenteId, int tamanho, int x, int y) {
        this.combatenteId = combatenteId;
        this.tamanho = tamanho;
        this.campanhaId = campanhaId;
        this.nome = nome;
        this.personagemId = personagemId;
        this.x = x;
        this.y = y;
    }

    void mover(int x, int y) {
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

    public Long getCombatenteId() {
        return combatenteId;
    }

    public int getTamanho() {
        return tamanho;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
