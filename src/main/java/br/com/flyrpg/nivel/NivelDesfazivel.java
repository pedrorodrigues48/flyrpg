package br.com.flyrpg.nivel;

import br.com.flyrpg.magia.MagiaService;
import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.Pericia;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** O personagem como estava antes de chegar a um nível. */
@Entity
@Table(name = "nivel_desfazivel")
public class NivelDesfazivel {

    @Embeddable
    public record Chave(@Column(name = "personagem_id") long personagemId, @Column(name = "nivel") int nivel)
            implements Serializable {
    }

    public record ClasseGuardada(String classe, int nivel, String subclasse) {
    }

    /** Só o que um nível muda. Itens, moedas e diário ficam como estão. */
    public record Retrato(List<ClasseGuardada> classes, Map<Atributo, Integer> atributos, Set<Pericia> pericias,
                          Set<String> talentos, int pvBase, Map<String, List<String>> escolhas,
                          List<MagiaService.Aprendida> magias) {
    }

    @EmbeddedId
    private Chave chave;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private Retrato antes;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm;

    protected NivelDesfazivel() {
    }

    NivelDesfazivel(Chave chave, Retrato antes) {
        this.chave = chave;
        this.antes = antes;
        this.criadoEm = Instant.now();
    }

    Retrato getAntes() {
        return antes;
    }
}
