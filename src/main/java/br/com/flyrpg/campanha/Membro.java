package br.com.flyrpg.campanha;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** A participação de um usuário numa campanha: é aqui que mora o papel. */
@Entity
@Table(name = "membro_campanha")
public class Membro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campanha_id", nullable = false, updatable = false)
    private long campanhaId;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private long usuarioId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private Papel papel;

    @Column(name = "personagem_id")
    private Long personagemId;

    @Column(name = "entrou_em", nullable = false, updatable = false)
    private Instant entrouEm;

    protected Membro() {
    }

    public Membro(long campanhaId, long usuarioId, Papel papel, Long personagemId) {
        this.campanhaId = campanhaId;
        this.usuarioId = usuarioId;
        this.papel = papel;
        this.personagemId = personagemId;
        this.entrouEm = Instant.now();
    }

    /** Trocar o personagem com que joga (ou ficar sem, com null). */
    public void jogarCom(Long personagemId) {
        this.personagemId = personagemId;
    }

    public boolean ehMestre() {
        return papel == Papel.MESTRE;
    }

    public Long getId() {
        return id;
    }

    public long getCampanhaId() {
        return campanhaId;
    }

    public long getUsuarioId() {
        return usuarioId;
    }

    public Papel getPapel() {
        return papel;
    }

    public Long getPersonagemId() {
        return personagemId;
    }
}
