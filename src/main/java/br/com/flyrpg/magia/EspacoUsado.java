package br.com.flyrpg.magia;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.io.Serializable;

/** Quantos espaços de um círculo já foram gastos. Círculo sem gasto não tem linha. */
@Entity
@Table(name = "espaco_de_magia_usado")
public class EspacoUsado {

    @Embeddable
    public record Chave(@Column(name = "personagem_id") long personagemId, @Column(name = "de_pacto") boolean dePacto,
                        @Column(name = "circulo") int circulo)
            implements Serializable {
    }

    @EmbeddedId
    private Chave chave;

    private int usados;

    protected EspacoUsado() {
    }

    EspacoUsado(Chave chave, int usados) {
        this.chave = chave;
        this.usados = usados;
    }

    Chave getChave() {
        return chave;
    }

    int getUsados() {
        return usados;
    }

    void setUsados(int usados) {
        this.usados = usados;
    }
}
