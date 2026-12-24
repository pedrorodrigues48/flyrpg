package br.com.flyrpg.combate.dto;

import br.com.flyrpg.dados.dto.RolagemDto;
import br.com.flyrpg.regras.dnd5e.DanoNoAlvo;
import java.util.List;

/** Como ficou o combate, e a conta de cada alvo. Só o mestre recebe. */
public record DanoAplicadoDto(CombateDto combate, List<NoAlvo> alvos) {

    /**
     * @param total                     o que chegou nos PV (e nos PV temporários)
     * @param salvaguardaDeConcentracao a que o personagem fez, se mantinha uma magia; senão null
     * @param concentracaoEncerrada     o nome da magia que caiu, ou null
     */
    public record NoAlvo(long combatenteId, String nome, List<DanoNoAlvo.Aplicada> danos, int total,
                         RolagemDto salvaguardaDeConcentracao, String concentracaoEncerrada) {
    }
}
