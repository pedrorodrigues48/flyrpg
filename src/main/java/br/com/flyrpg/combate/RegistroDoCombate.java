package br.com.flyrpg.combate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** Uma coisa que aconteceu no combate. */
@Entity
@Table(name = "registro_do_combate")
public class RegistroDoCombate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campanha_id", nullable = false, updatable = false)
    private long campanhaId;

    @Column(name = "combate_id", nullable = false, updatable = false)
    private long combateId;

    @Column(nullable = false, updatable = false)
    private int rodada;

    @Column(name = "texto_do_mestre", nullable = false, updatable = false)
    private String textoDoMestre;

    /** Sem os números que só o mestre vê; null quando a mesa não deve saber. */
    @Column(name = "texto_da_mesa", updatable = false)
    private String textoDaMesa;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(updatable = false)
    private RetratoDoCombate antes;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected RegistroDoCombate() {
    }

    RegistroDoCombate(Combate combate, String textoDoMestre, String textoDaMesa, RetratoDoCombate antes) {
        this.campanhaId = combate.getCampanhaId();
        this.combateId = combate.getId();
        this.rodada = combate.getRodada();
        this.textoDoMestre = textoDoMestre;
        this.textoDaMesa = textoDaMesa;
        this.antes = antes;
        this.criadoEm = Instant.now();
    }

    public Long getId() { return id; }
    public int getRodada() { return rodada; }
    public String getTextoDoMestre() { return textoDoMestre; }
    public String getTextoDaMesa() { return textoDaMesa; }
    public RetratoDoCombate getAntes() { return antes; }
    public Instant getCriadoEm() { return criadoEm; }
}
