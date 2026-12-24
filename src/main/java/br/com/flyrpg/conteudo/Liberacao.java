package br.com.flyrpg.conteudo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Um conteúdo liberado para uma campanha. Enquanto está PENDENTE, a mesa ainda não o vê. */
@Entity
@Table(name = "conteudo_na_campanha")
public class Liberacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "conteudo_id", nullable = false, updatable = false)
    private long conteudoId;

    @Column(name = "campanha_id", nullable = false, updatable = false)
    private long campanhaId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Situacao situacao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    /** Como estava quando o mestre aprovou; null enquanto está pendente. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "aprovado_como")
    private RetratoDoConteudo aprovadoComo;

    protected Liberacao() {
    }

    /** Nasce pendente. */
    Liberacao(long conteudoId, long campanhaId) {
        this.conteudoId = conteudoId;
        this.campanhaId = campanhaId;
        this.situacao = Situacao.PENDENTE;
        this.criadoEm = Instant.now();
    }

    /** Aprovar de novo é aceitar o que mudou desde a última vez. */
    Liberacao aprovar(Conteudo comoEsta) {
        this.situacao = Situacao.APROVADO;
        this.aprovadoComo = RetratoDoConteudo.de(comoEsta);
        return this;
    }

    public long getConteudoId() { return conteudoId; }
    public long getCampanhaId() { return campanhaId; }
    public Situacao getSituacao() { return situacao; }
    RetratoDoConteudo getAprovadoComo() { return aprovadoComo; }
}
