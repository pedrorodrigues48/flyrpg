package br.com.flyrpg.encontro;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Um encontro montado pelo mestre para uma campanha. */
@Entity
@Table(name = "encontro")
public class Encontro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campanha_id", nullable = false, updatable = false)
    private long campanhaId;

    @Column(nullable = false)
    private String nome;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "encontro_criatura", joinColumns = @JoinColumn(name = "encontro_id"))
    private List<Criatura> criaturas = new ArrayList<>();

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected Encontro() {
    }

    Encontro(long campanhaId, String nome, List<Criatura> criaturas) {
        this.campanhaId = campanhaId;
        this.criadoEm = Instant.now();
        reescrever(nome, criaturas);
    }

    final void reescrever(String nome, List<Criatura> criaturas) {
        this.nome = nome;
        this.criaturas.clear();
        this.criaturas.addAll(criaturas);
    }

    public Long getId() {
        return id;
    }

    public long getCampanhaId() {
        return campanhaId;
    }

    public String getNome() {
        return nome;
    }

    public List<Criatura> getCriaturas() {
        return List.copyOf(criaturas);
    }
}
