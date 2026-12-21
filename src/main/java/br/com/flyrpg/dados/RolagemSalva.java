package br.com.flyrpg.dados;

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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Uma linha do histórico: a Rolagem do domínio, mais quem rolou e quando. */
@Entity
@Table(name = "rolagem")
public class RolagemSalva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "usuario_id", nullable = false)
    private long usuarioId;

    @Column(name = "personagem_id")
    private Long personagemId;

    private String descricao;

    /** A campanha que vê a rolagem; null é rolagem só de quem rolou. */
    @Column(name = "campanha_id")
    private Long campanhaId;

    private boolean secreta;

    @Column(nullable = false)
    private String expressao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Modo modo;

    /** Vira a coluna jsonb: a lista inteira numa coluna só. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private List<Rolagem.DadoRolado> dados;

    private int bonus;

    private int total;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected RolagemSalva() {
    }

    public RolagemSalva(long usuarioId, Long personagemId, String descricao, Rolagem rolagem) {
        this.usuarioId = usuarioId;
        this.personagemId = personagemId;
        this.descricao = descricao;
        this.expressao = rolagem.expressao();
        this.modo = rolagem.modo();
        this.dados = rolagem.dados();
        this.bonus = rolagem.bonus();
        this.total = rolagem.total();
        this.criadoEm = Instant.now();
    }

    public void mostrarNaMesa(Long campanhaId, boolean secreta) {
        this.campanhaId = campanhaId;
        this.secreta = secreta;
    }

    public boolean isSecreta() {
        return secreta;
    }

    /** Volta a ser a Rolagem do domínio (pra saber de 20 natural, por exemplo). */
    public Rolagem comoRolagem() {
        return new Rolagem(expressao, modo, dados, bonus, total);
    }

    public Long getId() {
        return id;
    }

    public long getUsuarioId() {
        return usuarioId;
    }

    public Long getPersonagemId() {
        return personagemId;
    }

    public String getDescricao() {
        return descricao;
    }

    public Instant getCriadoEm() {
        return criadoEm;
    }
}
