package br.com.flyrpg.caracteristica;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.io.Serializable;

/** Os usos gastos de uma característica e se ela está ativa. Cheia e parada, não tem linha. */
@Entity
@Table(name = "uso_de_caracteristica")
public class UsoGuardado {

    @Embeddable
    public record Chave(@Column(name = "personagem_id") long personagemId,
                        @Column(name = "caracteristica") String caracteristica) implements Serializable {
    }

    @EmbeddedId
    private Chave chave;

    private int gastos;

    private boolean ativa;

    protected UsoGuardado() {
    }

    UsoGuardado(Chave chave) {
        this.chave = chave;
    }

    String getCaracteristica() {
        return chave.caracteristica();
    }

    int getGastos() {
        return gastos;
    }

    boolean isAtiva() {
        return ativa;
    }

    void mudar(int novosGastos, boolean novaAtiva) {
        this.gastos = novosGastos;
        this.ativa = novaAtiva;
    }
}
