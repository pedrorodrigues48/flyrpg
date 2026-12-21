package br.com.flyrpg.sessao;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Uma sessão da campanha: o resumo é de toda a mesa, as notas são só do mestre. */
@Entity
@Table(name = "sessao")
public class Sessao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campanha_id", nullable = false, updatable = false)
    private long campanhaId;

    @Column(nullable = false)
    private String titulo;

    @Column(name = "agendada_para")
    private Instant agendadaPara;

    @Column(nullable = false)
    private String resumo;

    @Column(name = "notas_do_mestre", nullable = false)
    private String notasDoMestre;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    protected Sessao() {
    }

    Sessao(long campanhaId, String titulo, Instant agendadaPara, String resumo, String notasDoMestre) {
        this.campanhaId = campanhaId;
        this.criadoEm = Instant.now();
        reescrever(titulo, agendadaPara, resumo, notasDoMestre);
    }

    final void reescrever(String titulo, Instant agendadaPara, String resumo, String notasDoMestre) {
        this.titulo = titulo;
        this.agendadaPara = agendadaPara;
        this.resumo = resumo;
        this.notasDoMestre = notasDoMestre;
        this.atualizadoEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public long getCampanhaId() {
        return campanhaId;
    }

    public String getTitulo() {
        return titulo;
    }

    public Instant getAgendadaPara() {
        return agendadaPara;
    }

    public String getResumo() {
        return resumo;
    }

    public String getNotasDoMestre() {
        return notasDoMestre;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getAtualizadoEm() {
        return atualizadoEm;
    }
}
