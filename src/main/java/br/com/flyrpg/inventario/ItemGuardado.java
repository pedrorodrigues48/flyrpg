package br.com.flyrpg.inventario;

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

/** Uma linha de item_inventario: o ItemNoInventario das regras, guardado. */
@Entity
@Table(name = "item_inventario")
public class ItemGuardado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "personagem_id", nullable = false, updatable = false)
    private long personagemId;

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

    protected ItemGuardado() {
    }

    ItemGuardado(long personagemId, ItemNoInventario item) {
        this.personagemId = personagemId;
        this.codigo = item.codigo();
        atualizar(item);
    }

    void atualizar(ItemNoInventario item) {
        this.nome = item.nome();
        this.categoria = item.categoria();
        this.pesoUnitarioEmLibras = item.pesoUnitarioEmLibras();
        this.quantidade = item.quantidade();
    }

    ItemNoInventario paraRegras() {
        return new ItemNoInventario(codigo, nome, categoria, pesoUnitarioEmLibras, quantidade);
    }

    String getCodigo() {
        return codigo;
    }
}
