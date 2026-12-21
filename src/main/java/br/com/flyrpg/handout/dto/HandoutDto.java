package br.com.flyrpg.handout.dto;

import br.com.flyrpg.handout.Handout;
import java.time.Instant;

/**
 * @param temImagem a imagem se busca em /handouts/{id}/imagem
 * @param revelado  o jogador só recebe handouts já revelados
 */
public record HandoutDto(long id, String titulo, String texto, boolean temImagem, boolean revelado,
                         Instant reveladoEm, Instant criadoEm) {

    public static HandoutDto de(Handout h, boolean temImagem) {
        return new HandoutDto(h.getId(), h.getTitulo(), h.getTexto(), temImagem, h.isRevelado(), h.getReveladoEm(),
                h.getCriadoEm());
    }
}
