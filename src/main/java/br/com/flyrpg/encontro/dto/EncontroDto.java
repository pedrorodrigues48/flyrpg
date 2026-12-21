package br.com.flyrpg.encontro.dto;

import br.com.flyrpg.regras.dnd5e.OrcamentoDeEncontro.Avaliacao;
import java.util.List;

/**
 * @param avaliacao a dificuldade para o grupo da mesa; null se ainda não há personagens na mesa
 */
public record EncontroDto(Long id, String nome, List<CriaturaDto> criaturas, int xpTotal, Avaliacao avaliacao) {

    public record CriaturaDto(String codigo, Long monstroId, String nome, String nd, int xp, int quantidade) {
    }
}
