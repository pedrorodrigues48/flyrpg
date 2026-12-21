package br.com.flyrpg.retrato;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

/** O retrato guardado de um personagem. Fica numa tabela própria para a ficha não carregar a imagem toda vez. */
@Entity
@Table(name = "retrato")
public class Retrato {

    @Id
    @Column(name = "personagem_id")
    private Long personagemId;

    @Column(nullable = false)
    private String tipo;

    @Column(nullable = false)
    private byte[] imagem;

    @Column(name = "atualizado_em", nullable = false)
    private Instant atualizadoEm;

    protected Retrato() {
    }

    Retrato(long personagemId, Imagem imagem) {
        this.personagemId = personagemId;
        trocar(imagem);
    }

    void trocar(Imagem nova) {
        this.tipo = nova.tipo();
        this.imagem = nova.bytes();
        this.atualizadoEm = Instant.now();
    }

    public String getTipo() {
        return tipo;
    }

    public byte[] getImagem() {
        return imagem;
    }

    public Instant getAtualizadoEm() {
        return atualizadoEm;
    }
}
