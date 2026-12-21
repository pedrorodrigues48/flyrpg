package br.com.flyrpg.diario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "anotacao")
public class Anotacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "personagem_id", nullable = false, updatable = false)
    private long personagemId;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String texto;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    protected Anotacao() {
    }

    Anotacao(long personagemId, String titulo, String texto) {
        this.personagemId = personagemId;
        this.titulo = titulo;
        this.texto = texto;
        this.criadoEm = Instant.now();
        this.atualizadoEm = criadoEm;
    }

    void reescrever(String novoTitulo, String novoTexto) {
        this.titulo = novoTitulo;
        this.texto = novoTexto;
        this.atualizadoEm = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getTexto() {
        return texto;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }

    public Instant getAtualizadoEm() {
        return atualizadoEm;
    }
}
