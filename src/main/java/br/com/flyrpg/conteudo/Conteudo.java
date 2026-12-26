package br.com.flyrpg.conteudo;

import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.dnd5e.Efeito;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Uma linha do compêndio: do SRD ou criada por alguém. O formato de "dados" depende do tipo. */
@Entity
@Table(name = "conteudo")
public class Conteudo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private Sistema sistema;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private TipoDeConteudo tipo;

    /** Não muda quando o nome muda: é por ele que personagens e campanhas apontam para cá. */
    @Column(nullable = false, updatable = false)
    private String codigo;

    @Column(nullable = false)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private Origem origem;

    @Column(name = "dono_id", updatable = false)
    private Long donoId;

    @Column(nullable = false)
    private String fonte;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private Map<String, Object> dados;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private List<Efeito> efeitos;

    @Column(name = "apagado_em")
    private Instant apagadoEm;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    protected Conteudo() {
    }

    /** Um conteúdo criado por alguém. Os do SRD entram pelo CarregadorDoSrd. */
    Conteudo(long donoId, TipoDeConteudo tipo, String codigo, String nome, String fonte, Map<String, Object> dados,
             List<Efeito> efeitos) {
        this.sistema = tipo.sistema();
        this.origem = Origem.USUARIO;
        this.donoId = donoId;
        this.tipo = tipo;
        this.codigo = codigo;
        this.criadoEm = Instant.now();
        reescrever(nome, fonte, dados, efeitos);
    }

    final void reescrever(String nome, String fonte, Map<String, Object> dados, List<Efeito> efeitos) {
        this.nome = nome;
        this.fonte = fonte;
        this.dados = dados;
        this.efeitos = efeitos;
        this.atualizadoEm = Instant.now();
    }

    void apagar() {
        this.apagadoEm = Instant.now();
    }

    public boolean ehDe(long usuarioId) {
        return donoId != null && donoId == usuarioId;
    }

    public Long getId() { return id; }
    public Long getDonoId() { return donoId; }
    public Sistema getSistema() { return sistema; }
    public TipoDeConteudo getTipo() { return tipo; }
    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public Origem getOrigem() { return origem; }
    public String getFonte() { return fonte; }
    public Map<String, Object> getDados() { return dados; }
    public List<Efeito> getEfeitos() { return efeitos; }
}
