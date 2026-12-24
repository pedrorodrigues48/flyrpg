package br.com.flyrpg.loja;

import br.com.flyrpg.regras.dnd5e.Moeda;
import br.com.flyrpg.regras.dnd5e.Preco;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.List;

/** Uma prateleira: o item, o preço desta loja e quantos ela tem. */
@Entity
@Table(name = "loja_item")
public class ItemDaLoja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "loja_id", nullable = false, updatable = false)
    private long lojaId;

    @Column(nullable = false, updatable = false)
    private String codigo;

    @Column(nullable = false)
    private String nome;

    @Column(name = "preco_quantidade", nullable = false)
    private int precoQuantidade;

    @Enumerated(EnumType.STRING)
    @Column(name = "preco_moeda", nullable = false)
    private Moeda precoMoeda;

    /** Nulo quando não acaba. */
    private Integer estoque;

    protected ItemDaLoja() {
    }

    ItemDaLoja(long lojaId, String codigo, String nome) {
        this.lojaId = lojaId;
        this.codigo = codigo;
        this.nome = nome;
    }

    ItemDaLoja vender(Preco preco, Integer novoEstoque) {
        this.precoQuantidade = preco.quantidade();
        this.precoMoeda = preco.moeda();
        this.estoque = novoEstoque;
        return this;
    }

    void baixar(int quantidade) {
        if (estoque == null) {
            return;
        }
        if (quantidade > estoque) {
            throw new RegraVioladaException(List.of(estoque == 0 ? nome + " acabou"
                    : "A loja só tem " + estoque + " de " + nome));
        }
        estoque -= quantidade;
    }

    public Long getId() { return id; }
    long getLojaId() { return lojaId; }
    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public Preco getPreco() { return new Preco(precoQuantidade, precoMoeda); }
    public Integer getEstoque() { return estoque; }
}
