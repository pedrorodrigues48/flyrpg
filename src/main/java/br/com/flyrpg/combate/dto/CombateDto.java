package br.com.flyrpg.combate.dto;

import br.com.flyrpg.regras.dnd5e.FaixaDePv;
import java.util.List;

/**
 * O combate visto por quem pediu, já na ordem de iniciativa.
 *
 * @param ativo false quando não há combate: o resto vem vazio
 */
public record CombateDto(boolean ativo, int rodada, Long turnoAtualId, List<CombatenteDto> combatentes) {

    public static final CombateDto NENHUM = new CombateDto(false, 0, null, List.of());

    /**
     * @param tipo         MONSTRO ou PERSONAGEM
     * @param temFicha     se dá para abrir a ficha do monstro e rolar as ações; sempre false para os jogadores
     * @param pvAtual      só o mestre (e o dono, no caso do personagem) recebe os números; os outros veem a faixa
     * @param classeDeArmadura só o mestre vê a CA dos monstros
     */
    public record CombatenteDto(Long id, String nome, String tipo, Long personagemId, boolean temFicha,
                                Integer iniciativa,
                                Integer pvAtual, Integer pvMaximo, FaixaDePv faixa, Integer classeDeArmadura,
                                List<String> condicoes, List<String> codigosDasCondicoes) {
    }
}
