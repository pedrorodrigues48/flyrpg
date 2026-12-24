package br.com.flyrpg.loja;

import br.com.flyrpg.loja.dto.PedidoDeLoja;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Uma loja da campanha. Fechada, só o mestre sabe que ela existe. */
@Entity
@Table(name = "loja")
public class Loja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campanha_id", nullable = false, updatable = false)
    private long campanhaId;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String descricao;

    @Column(nullable = false)
    private boolean aberta;

    /** Quantos % do preço ela paga ao jogador; 0 = não compra. */
    @Column(name = "compra_por", nullable = false)
    private int compraPor;

    protected Loja() {
    }

    Loja(long campanhaId, PedidoDeLoja pedido) {
        this.campanhaId = campanhaId;
        mudar(pedido);
    }

    final void mudar(PedidoDeLoja pedido) {
        this.nome = pedido.nome();
        this.descricao = pedido.descricao();
        this.aberta = pedido.aberta();
        this.compraPor = pedido.compraPor();
    }

    public Long getId() { return id; }
    long getCampanhaId() { return campanhaId; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public boolean isAberta() { return aberta; }
    public int getCompraPor() { return compraPor; }
}
