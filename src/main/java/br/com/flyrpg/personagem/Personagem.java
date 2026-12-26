package br.com.flyrpg.personagem;

import br.com.flyrpg.regras.Sistema;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Table;
import java.time.Instant;

/**
 * O que todo personagem tem, de qualquer sistema: de quem é e como se chama. A ficha fica na tabela
 * do sistema dele (PersonagemDnd5e, Agente). O portal conhece só esta classe.
 */
@Entity
@Table(name = "personagem")
@Inheritance(strategy = InheritanceType.JOINED)
@DiscriminatorColumn(name = "sistema")
public abstract class Personagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "dono_id", nullable = false, updatable = false)
    private long donoId;

    /** Quem grava é o próprio JPA, pelo tipo do personagem. */
    @Column(insertable = false, updatable = false)
    @Enumerated(EnumType.STRING)
    private Sistema sistema;

    @Column(nullable = false)
    private String nome;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Personagem() {
    }

    protected Personagem(long donoId, Sistema sistema, String nome) {
        this.donoId = donoId;
        this.sistema = sistema;
        this.nome = nome;
        this.criadoEm = Instant.now();
    }

    public boolean ehDe(long usuarioId) {
        return donoId == usuarioId;
    }

    public Long getId() {
        return id;
    }

    public long getDonoId() {
        return donoId;
    }

    public Sistema getSistema() {
        return sistema;
    }

    public String getNome() {
        return nome;
    }
}
