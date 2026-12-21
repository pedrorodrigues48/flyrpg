package br.com.flyrpg.personagem;

import br.com.flyrpg.regras.dnd5e.RolagemDeAtributos;
import br.com.flyrpg.regras.dnd5e.RolagemDeAtributos.ValorRolado;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Os seis 4d6 rolados no servidor, esperando virar um personagem. */
@Entity
@Table(name = "rolagem_de_atributos")
public class RolagemDeAtributosSalva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false, updatable = false)
    private long usuarioId;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, updatable = false)
    private List<ValorRolado> valores;

    private boolean usada;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected RolagemDeAtributosSalva() {
    }

    public RolagemDeAtributosSalva(long usuarioId, List<ValorRolado> valores) {
        this.usuarioId = usuarioId;
        this.valores = List.copyOf(valores);
        this.criadoEm = Instant.now();
    }

    /** Só os seis números finais, na ordem em que saíram. */
    public List<Integer> numeros() {
        return RolagemDeAtributos.valores(valores);
    }

    void marcarComoUsada() {
        this.usada = true;
    }

    public Long getId() {
        return id;
    }

    public long getUsuarioId() {
        return usuarioId;
    }

    public List<ValorRolado> getValores() {
        return valores;
    }

    public boolean isUsada() {
        return usada;
    }
}
