package br.com.flyrpg.encontro;

import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.regras.dnd5e.OrcamentoDeEncontro.Avaliacao;
import br.com.flyrpg.sistema.DeUmSistema;
import java.util.List;

/** O que o mestre põe contra o grupo: os monstros do D&D, as ameaças do OP. */
public interface Inimigos extends DeUmSistema {

    /**
     * @param conteudoId  o id na tabela conteudo, que todos têm
     * @param codigo      só dos que vêm no FlyRPG; null nos que alguém criou
     * @param desafio     o ND, o VD
     * @param xp          0 nos sistemas sem XP
     * @param modificador o que soma na iniciativa
     * @param casas       quantas casas de lado ocupa no mapa
     */
    record Inimigo(long conteudoId, String codigo, String nome, String desafio, int xp, int pv, int defesa, int modificador,
                   int casas) {
    }

    /** Pelo código ou pelo id. 404 se não existe ou não está na mão do mestre. Quem chama confere que ele é o mestre. */
    Inimigo daMesa(long campanhaId, long mestreId, String codigo, Long id);

    /** O que já está num encontro ou num combate: vale mesmo que tenha sido apagado. */
    Inimigo emUso(String codigo, Long id);

    /** A dificuldade para o grupo; null se o sistema não mede ou se não há grupo. */
    Avaliacao avaliar(List<Personagem> grupo, int xpTotal);
}
