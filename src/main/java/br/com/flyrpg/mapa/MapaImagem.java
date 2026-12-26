package br.com.flyrpg.mapa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** A imagem de fundo, inteira. Fica à parte para o mapa não carregar o arquivo toda vez. */
@Entity
@Table(name = "mapa_imagem")
public class MapaImagem {

    @Id
    @Column(name = "campanha_id")
    private Long campanhaId;

    @Column(nullable = false)
    private String tipo;

    @Column(nullable = false)
    private byte[] imagem;

    /** Em pixels. */
    private int largura;
    private int altura;

    protected MapaImagem() {
    }

    MapaImagem(long campanhaId, ImagemDoMapa.Medida medida) {
        this.campanhaId = campanhaId;
        this.tipo = medida.imagem().tipo();
        this.imagem = medida.imagem().bytes();
        this.largura = medida.largura();
        this.altura = medida.altura();
    }

    public String getTipo() {
        return tipo;
    }

    public byte[] getImagem() {
        return imagem;
    }
}
