package br.com.flyrpg.wiki;

import br.com.flyrpg.wiki.dto.PedidoDeEntrada;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** Uma página da wiki da campanha. */
@Entity
@Table(name = "wiki_entrada")
public class Entrada {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campanha_id", nullable = false, updatable = false)
    private long campanhaId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoDeEntrada tipo;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String texto;

    @Column(name = "notas_do_mestre", nullable = false)
    private String notasDoMestre;

    @Column(nullable = false)
    private boolean revelada;

    @Column(nullable = false)
    private String quando;

    private Integer ordem;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    protected Entrada() {
    }

    Entrada(long campanhaId, PedidoDeEntrada pedido) {
        this.campanhaId = campanhaId;
        this.criadoEm = Instant.now();
        reescrever(pedido);
    }

    final void reescrever(PedidoDeEntrada p) {
        tipo = p.tipo();
        titulo = p.titulo();
        texto = p.texto();
        notasDoMestre = p.notasDoMestre();
        revelada = p.revelada();
        // Quando e ordem só fazem sentido na linha do tempo
        quando = p.tipo() == TipoDeEntrada.EVENTO ? p.quando() : "";
        ordem = p.tipo() == TipoDeEntrada.EVENTO ? p.ordem() : null;
        atualizadoEm = Instant.now();
    }

    public Long getId() { return id; }
    public TipoDeEntrada getTipo() { return tipo; }
    public String getTitulo() { return titulo; }
    public String getTexto() { return texto; }
    public String getNotasDoMestre() { return notasDoMestre; }
    public boolean isRevelada() { return revelada; }
    public String getQuando() { return quando; }
    public Integer getOrdem() { return ordem; }
    public Instant getAtualizadoEm() { return atualizadoEm; }
}
