package br.com.flyrpg.tesouro;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Uma linha do registro: o que alguém recebeu, comprou, vendeu, guardou ou pegou do baú. */
@Entity
@Table(name = "tesouro_entregue")
public class Entrega {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campanha_id", nullable = false, updatable = false)
    private long campanhaId;

    @Column(name = "personagem_id")
    private Long personagemId;

    @Column(nullable = false)
    private String personagem;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false)
    private String entregue;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Entrega() {
    }

    /** @param personagemId null quando foi para o baú do grupo */
    Entrega(long campanhaId, Long personagemId, String personagem, String descricao, String entregue) {
        this.campanhaId = campanhaId;
        this.personagemId = personagemId;
        this.personagem = personagem;
        this.descricao = descricao;
        this.entregue = entregue;
        this.criadoEm = Instant.now();
    }

    public Long getId() { return id; }
    public String getPersonagem() { return personagem; }
    public String getDescricao() { return descricao; }
    public String getEntregue() { return entregue; }
    public Instant getCriadoEm() { return criadoEm; }
}
