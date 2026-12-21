package br.com.flyrpg.bestiario.dto;

import br.com.flyrpg.regras.dnd5e.Atributos;
import br.com.flyrpg.regras.dnd5e.Monstro;

/**
 * Um monstro, do SRD ou da campanha.
 *
 * @param codigo   o código do monstro do SRD; null nos da campanha
 * @param id       o id do monstro da campanha; null nos do SRD
 * @param deslocamento em pés
 */
public record MonstroDto(String codigo, Long id, boolean proprio, String nome, String tamanho, String tipo,
                         String alinhamento, int classeDeArmadura, int pv, String dadosDeVida, int deslocamento,
                         Atributos atributos, String nd, int xp, String acoes) {

    public static MonstroDto doSrd(Monstro m) {
        return new MonstroDto(m.codigo(), null, false, m.nome(), m.tamanho(), m.tipo(), m.alinhamento(),
                m.classeDeArmadura(), m.pv(), m.dadosDeVida(), m.deslocamento(), m.atributos(), m.nd(), m.xp(),
                m.acoes());
    }
}
