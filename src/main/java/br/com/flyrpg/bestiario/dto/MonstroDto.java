package br.com.flyrpg.bestiario.dto;

import br.com.flyrpg.conteudo.CarregadorDoSrd;
import br.com.flyrpg.regras.dnd5e.Atributos;
import br.com.flyrpg.regras.dnd5e.Monstro;

/**
 * Um monstro, do SRD ou da campanha.
 *
 * @param codigo   o código do monstro do SRD; null nos da campanha
 * @param id       o id do monstro da campanha; null nos do SRD
 * @param deslocamento em pés
 * @param fonte    "SRD 5.1", ou de onde o mestre tirou (pode ser vazia)
 */
public record MonstroDto(String codigo, Long id, boolean proprio, String nome, String tamanho, String tipo,
                         String alinhamento, int classeDeArmadura, int pv, String dadosDeVida, int deslocamento,
                         Atributos atributos, String nd, int xp, String acoes, String fonte) {

    public static MonstroDto doSrd(Monstro m) {
        return de(m.codigo(), null, CarregadorDoSrd.FONTE, m);
    }

    public static MonstroDto proprio(long id, String fonte, Monstro m) {
        return de(null, id, fonte, m);
    }

    private static MonstroDto de(String codigo, Long id, String fonte, Monstro m) {
        return new MonstroDto(codigo, id, id != null, m.nome(), m.tamanho(), m.tipo(), m.alinhamento(),
                m.classeDeArmadura(), m.pv(), m.dadosDeVida(), m.deslocamento(), m.atributos(), m.nd(), m.xp(),
                m.acoes(), fonte);
    }
}
