package br.com.flyrpg.tesouro;

import br.com.flyrpg.regras.dnd5e.CategoriaDeItem;
import br.com.flyrpg.regras.dnd5e.ItemNoInventario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Uma linha do baú do grupo. */
@Entity
@Table(name = "bau_item")
public class ItemDoBau {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campanha_id", nullable = false, updatable = false)
    private long campanhaId;

    @Column(nullable = false, updatable = false)
    private String codigo;

    @Column(nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CategoriaDeItem categoria;

    @Column(name = "peso_unitario_lb", nullable = false)
    private double pesoUnitarioEmLibras;

    private int quantidade;

    @Column(name = "cargas_gastas", nullable = false)
    private int cargasGastas;

    protected ItemDoBau() {
    }

    ItemDoBau(long campanhaId, ItemNoInventario item) {
        this.campanhaId = campanhaId;
        this.codigo = item.codigo();
        this.nome = item.nome();
        this.categoria = item.categoria();
        this.pesoUnitarioEmLibras = item.pesoUnitarioEmLibras();
        this.quantidade = item.quantidade();
    }

    ItemNoInventario paraRegras() {
        return new ItemNoInventario(codigo, nome, categoria, pesoUnitarioEmLibras, quantidade);
    }

    void mudarQuantidade(int nova) {
        this.quantidade = nova;
    }

    void passarCargas(int quantas) {
        this.cargasGastas = Math.max(0, cargasGastas + quantas);
    }

    int getCargasGastas() {
        return cargasGastas;
    }

    int getQuantidade() {
        return quantidade;
    }

    String getCodigo() {
        return codigo;
    }
}
