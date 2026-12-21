package br.com.flyrpg.mapa.dto;

import java.util.List;

/**
 * @param podeMover a ficha é minha (ou eu sou o mestre)
 * @param tipo      PERSONAGEM ou MARCA
 * @param dono      de quem é o personagem (null nas marcas)
 */
public record MapaDto(int largura, int altura, List<FichaDto> fichas, List<PersonagemFora> foraDoMapa) {

    public record FichaDto(long id, String nome, String tipo, Long personagemId, String dono, int x, int y,
                           boolean podeMover) {
    }

    /** Personagem da mesa que ainda não está no mapa. */
    public record PersonagemFora(long personagemId, String nome, String dono, boolean meu) {
    }
}
