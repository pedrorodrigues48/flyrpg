package br.com.flyrpg.inventario;

import br.com.flyrpg.regras.dnd5e.CategoriaDeItem;
import br.com.flyrpg.regras.dnd5e.Item;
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

    /** Vestido, empunhado ou carregado do jeito que ele pede. */
    @Column(name = "em_uso", nullable = false)
    private boolean emUso;

    @Column(nullable = false)
    private boolean sintonizado;

    /** De todas as unidades desta linha juntas. */
    @Column(name = "cargas_gastas", nullable = false)
    private int cargasGastas;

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

    /** Quem confere se pode são as regras (Equipamento). */
    void usar(boolean novoUso, boolean novaSintonia) {
        this.emUso = novoUso;
        this.sintonizado = novaSintonia;
    }

    /** O que dá para saber só com a linha, quando o item não está mais no catálogo. */
    Item semCatalogo() {
        return Item.comum(codigo, nome, CategoriaDeItem.PROPRIO, pesoUnitarioEmLibras, null);
    }

    /** O total vem do catálogo, e quem criou o item pode ter diminuído: nunca passa dele. */
    void gastarCargas(int gastas, int total) {
        this.cargasGastas = Math.clamp(gastas, 0, total);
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

    boolean isEmUso() {
        return emUso;
    }

    boolean isSintonizado() {
        return sintonizado;
    }

    String getCodigo() {
        return codigo;
    }
}
