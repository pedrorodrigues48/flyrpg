package br.com.flyrpg.agenda;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.DayOfWeek;

/** Um horário em que um membro da campanha pode jogar. */
@Entity
@Table(name = "disponibilidade")
public class Disponibilidade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campanha_id", nullable = false, updatable = false)
    private long campanhaId;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private long usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private DayOfWeek dia;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private Periodo periodo;

    protected Disponibilidade() {
    }

    Disponibilidade(long campanhaId, long usuarioId, DayOfWeek dia, Periodo periodo) {
        this.campanhaId = campanhaId;
        this.usuarioId = usuarioId;
        this.dia = dia;
        this.periodo = periodo;
    }

    public long getUsuarioId() {
        return usuarioId;
    }

    public DayOfWeek getDia() {
        return dia;
    }

    public Periodo getPeriodo() {
        return periodo;
    }
}
