package br.com.flyrpg.tabela;

import br.com.flyrpg.tabela.dto.PedidoDeTabela;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Uma tabela aleatória como a pessoa escreveu. */
@Entity
@Table(name = "tabela_aleatoria")
public class TabelaSalva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private long usuarioId;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String texto;

    protected TabelaSalva() {
    }

    TabelaSalva(long usuarioId, PedidoDeTabela pedido) {
        this.usuarioId = usuarioId;
        reescrever(pedido);
    }

    final void reescrever(PedidoDeTabela pedido) {
        this.nome = pedido.nome();
        this.texto = pedido.texto();
    }

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getTexto() { return texto; }
}
