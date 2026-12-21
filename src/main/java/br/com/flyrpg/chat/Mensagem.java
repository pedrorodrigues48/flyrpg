package br.com.flyrpg.chat;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Uma mensagem do chat da campanha. */
@Entity
@Table(name = "chat_mensagem")
public class Mensagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campanha_id", nullable = false, updatable = false)
    private long campanhaId;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private long usuarioId;

    @Column(nullable = false, updatable = false)
    private String texto;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Mensagem() {
    }

    Mensagem(long campanhaId, long usuarioId, String texto) {
        this.campanhaId = campanhaId;
        this.usuarioId = usuarioId;
        this.texto = texto;
        this.criadoEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public long getUsuarioId() {
        return usuarioId;
    }

    public String getTexto() {
        return texto;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
