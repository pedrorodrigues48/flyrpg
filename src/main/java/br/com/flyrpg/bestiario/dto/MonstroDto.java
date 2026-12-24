package br.com.flyrpg.bestiario.dto;

import br.com.flyrpg.conteudo.Conteudo;
import br.com.flyrpg.conteudo.Origem;
import br.com.flyrpg.conteudo.dto.ConteudoDto.DeOnde;
import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.Atributos;
import br.com.flyrpg.regras.dnd5e.Condicao;
import br.com.flyrpg.regras.dnd5e.Defesa;
import br.com.flyrpg.regras.dnd5e.Habilidade;
import br.com.flyrpg.regras.dnd5e.Monstro;
import br.com.flyrpg.regras.dnd5e.Pericia;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Um monstro, do SRD ou da campanha. Os campos são os do {@link Monstro}.
 *
 * @param codigo     o código do monstro do SRD; null nos da campanha
 * @param id         o id do monstro da campanha; null nos do SRD
 * @param conteudoId o id na tabela conteudo, que todos têm
 * @param origem     a etiqueta; num encontro ou combate não diz de quem é
 * @param fonte      "SRD 5.1", ou de onde o mestre tirou (pode ser vazia)
 */
public record MonstroDto(String codigo, Long id, long conteudoId, boolean proprio, DeOnde origem, String nome,
                         String tamanho, String tipo,
                         String alinhamento, int classeDeArmadura, String armadura, int pv, String dadosDeVida,
                         int deslocamento, Integer voo, boolean paira, Integer natacao, Integer escalada, Integer escavacao,
                         Atributos atributos, String nd, int xp,
                         Map<Atributo, Integer> salvaguardas, Map<Pericia, Integer> pericias,
                         List<Defesa> defesas, Set<Condicao> condicoesImunes, boolean imuneAExaustao,
                         String sentidos, Integer percepcaoPassiva, String idiomas, String descricao,
                         List<Habilidade> habilidades, String acoes, String fonte) {

    /** @param quemVe para a etiqueta "Meu" ou "Da campanha" */
    public static MonstroDto de(Conteudo conteudo, Monstro m, long quemVe) {
        boolean doSrd = conteudo.getOrigem() == Origem.SRD;
        return new MonstroDto(doSrd ? conteudo.getCodigo() : null, doSrd ? null : conteudo.getId(), conteudo.getId(), !doSrd,
                doSrd ? DeOnde.SRD : conteudo.ehDe(quemVe) ? DeOnde.MEU : DeOnde.CAMPANHA,
                m.nome(), m.tamanho(), m.tipo(), m.alinhamento(), m.classeDeArmadura(), m.armadura(), m.pv(),
                m.dadosDeVida(), m.deslocamento(), m.voo(), m.paira(), m.natacao(), m.escalada(), m.escavacao(),
                m.atributos(), m.nd(), m.xp(), m.salvaguardas(), m.pericias(), m.defesas(), m.condicoesImunes(),
                m.imuneAExaustao(), m.sentidos(), m.percepcaoPassiva(), m.idiomas(), m.descricao(), m.habilidades(),
                m.acoes(), conteudo.getFonte());
    }
}
