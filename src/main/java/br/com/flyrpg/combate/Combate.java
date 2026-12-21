package br.com.flyrpg.combate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** O combate em andamento de uma campanha. */
@Entity
@Table(name = "combate")
public class Combate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campanha_id", nullable = false, updatable = false)
    private long campanhaId;

    @Column(nullable = false)
    private int rodada;

    @Column(name = "turno_atual_id")
    private Long turnoAtualId;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Combate() {
    }

    Combate(long campanhaId) {
        this.campanhaId = campanhaId;
        this.rodada = 1;
        this.criadoEm = Instant.now();
    }

    void passarAVez(Long combatenteId, int novaRodada) {
        this.turnoAtualId = combatenteId;
        this.rodada = novaRodada;
    }

    public Long getId() {
        return id;
    }

    public long getCampanhaId() {
        return campanhaId;
    }

    public int getRodada() {
        return rodada;
    }

    public Long getTurnoAtualId() {
        return turnoAtualId;
    }
}
