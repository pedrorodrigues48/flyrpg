package br.com.flyrpg.campanha;

import br.com.flyrpg.regras.Sistema;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Uma linha da tabela campanha. */
@Entity
@Table(name = "campanha")
public class Campanha {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private Sistema sistema;

    @Column(name = "codigo_convite", nullable = false, unique = true)
    private String codigoDeConvite;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Campanha() {
    }

    public Campanha(Sistema sistema, String nome, String descricao) {
        this.sistema = sistema;
        this.nome = nome;
        this.descricao = descricao;
        this.codigoDeConvite = CodigoDeConvite.novo();
        this.criadoEm = Instant.now();
    }

    public void editar(String nome, String descricao) {
        this.nome = nome;
        this.descricao = descricao;
    }

    /** O código antigo deixa de valer: serve para quando o link vazou. */
    public void trocarCodigoDeConvite() {
        this.codigoDeConvite = CodigoDeConvite.novo();
    }

    public String getCodigoDeConvite() {
        return codigoDeConvite;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public Sistema getSistema() {
        return sistema;
    }
}
