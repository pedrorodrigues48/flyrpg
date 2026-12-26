package br.com.flyrpg.combate.dto;

import br.com.flyrpg.dados.dto.RolagemDto;
import br.com.flyrpg.regras.dnd5e.DanoNoAlvo;
import java.util.List;

/** Como ficou o combate, e a conta de cada alvo. Só o mestre recebe. */
public record DanoAplicadoDto(CombateDto combate, List<NoAlvo> alvos) {

    /** O mestre rola: salvaguarda de Constituição contra a CD, ou o monstro perde a magia. */
    public record ConcentracaoDoMonstro(String magia, int cd) {
    }

    /**
     * @param total                     o que chegou nos PV (e nos PV temporários)
     * @param salvaguardaDeConcentracao a que o personagem fez, se mantinha uma magia; senão null
     * @param concentracaoEncerrada     o nome da magia que caiu, ou null
     * @param concentracaoDoMonstro o aviso de que o monstro precisa da salvaguarda; null se não se concentrava
     */
    public record NoAlvo(long combatenteId, String nome, List<DanoNoAlvo.Aplicada> danos, int total,
                         RolagemDto salvaguardaDeConcentracao, String concentracaoEncerrada,
                         ConcentracaoDoMonstro concentracaoDoMonstro) {
    }
}
