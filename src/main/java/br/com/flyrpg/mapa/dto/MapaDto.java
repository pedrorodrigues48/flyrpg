package br.com.flyrpg.mapa.dto;

import br.com.flyrpg.regras.dnd5e.FaixaDePv;
import java.util.List;

/**
 * O mapa como quem pediu pode ver. Com névoa, o jogador não recebe as fichas escondidas.
 *
 * @param nevoa         se está ligada
 * @param reveladas     uma casa por letra, linha por linha: 1 revelada, 0 escondida; null sem névoa
 * @param imagem        a versão da imagem de fundo, para saber quando buscar de novo; null se não tem
 * @param monstrosFora  os do combate que ainda não estão no mapa; só o mestre recebe
 */
public record MapaDto(int largura, int altura, double metrosPorCasa, List<FichaDto> fichas, List<PersonagemFora> foraDoMapa,
                      List<MonstroFora> monstrosFora, boolean nevoa, String reveladas, Integer imagem) {

    /**
     * @param podeMover a ficha é minha (ou eu sou o mestre)
     * @param tipo      PERSONAGEM, MONSTRO ou MARCA
     * @param dono      de quem é o personagem (null nos outros)
     * @param tamanho   em casas de lado
     * @param faixa     como o monstro parece estar; null nos outros
     * @param daVez     é o turno dele no combate
     * @param escondida está toda na névoa: só o mestre recebe (e o dono, no próprio personagem)
     */
    public record FichaDto(long id, String nome, String tipo, Long personagemId, String dono, int x, int y,
                           boolean podeMover, int tamanho, FaixaDePv faixa, boolean daVez, boolean escondida) {
    }

    /** Personagem da mesa que ainda não está no mapa. */
    public record PersonagemFora(long personagemId, String nome, String dono, boolean meu) {
    }

    public record MonstroFora(long combatenteId, String nome) {
    }
}
