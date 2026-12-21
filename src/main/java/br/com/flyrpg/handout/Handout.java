package br.com.flyrpg.handout;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Uma carta, pista ou imagem do mestre. Enquanto não é revelada, só o mestre enxerga. */
@Entity
@Table(name = "handout")
public class Handout {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campanha_id", nullable = false, updatable = false)
    private long campanhaId;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String texto;

    @Column(nullable = false)
    private boolean revelado;

    @Column(name = "revelado_em")
    private Instant reveladoEm;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Handout() {
    }

    Handout(long campanhaId, String titulo, String texto) {
        this.campanhaId = campanhaId;
        this.criadoEm = Instant.now();
        reescrever(titulo, texto);
    }

    final void reescrever(String titulo, String texto) {
        this.titulo = titulo;
        this.texto = texto;
    }

    void revelar() {
        if (!revelado) {
            revelado = true;
            reveladoEm = Instant.now();
        }
    }

    void esconder() {
        revelado = false;
        reveladoEm = null;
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

    public String getTexto() {
        return texto;
    }

    public boolean isRevelado() {
        return revelado;
    }

    public Instant getReveladoEm() {
        return reveladoEm;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
