package br.com.flyrpg.op;

import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.op.Agente;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

/** O agente do OP. A ficha é um valor só, trocado inteiro: quem muda são as regras. */
@Entity
@Table(name = "personagem_op")
@PrimaryKeyJoinColumn(name = "personagem_id")
@DiscriminatorValue("OP")
public class PersonagemOp extends Personagem {

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private Agente ficha;

    /** Antes de cada passo de NEX, do mais antigo para o mais novo. */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private List<Agente> anteriores;

    protected PersonagemOp() {
    }

    PersonagemOp(long donoId, String nome, Agente ficha, List<Agente> anteriores) {
        super(donoId, Sistema.OP, nome);
        this.ficha = ficha;
        this.anteriores = List.copyOf(anteriores);
    }

    /** O personagem de outro sistema, aqui, não existe. */
    public static PersonagemOp de(Personagem personagem) {
        if (personagem instanceof PersonagemOp op) {
            return op;
        }
        throw new NaoEncontradoException("Personagem não encontrado");
    }

    public Agente getFicha() {
        return ficha;
    }

    List<Agente> getAnteriores() {
        return anteriores;
    }

    void mudar(Agente nova) {
        this.ficha = nova;
    }

    void subir(Agente nova) {
        List<Agente> todos = new ArrayList<>(anteriores);
        todos.add(ficha);
        this.anteriores = List.copyOf(todos);
        this.ficha = nova;
    }

    /** Volta para a ficha dada, que é a anterior já com o que mudou desde então. */
    void desfazer(Agente anterior) {
        this.anteriores = List.copyOf(anteriores.subList(0, anteriores.size() - 1));
        this.ficha = anterior;
    }
}
