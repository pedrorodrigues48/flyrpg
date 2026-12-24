package br.com.flyrpg.regras.dnd5e;

import java.util.Map;
import java.util.Set;

/**
 * Uma raça (já com a sub-raça do SRD, ex.: Anão da Colina).
 *
 * @param bonusDeAtributo           bônus fixos, ex.: CON +2
 * @param atributosAEscolher        quantos atributos diferentes o jogador escolhe pra ganhar +1 (Meio-Elfo: 2)
 * @param atributosProibidosNaEscolha atributos que não podem ser escolhidos (Meio-Elfo: CAR, que já ganhou +2)
 * @param pericias                  perícias que a raça já dá
 * @param periciasAEscolher         quantas perícias quaisquer o jogador escolhe (Meio-Elfo: 2)
 * @param pvExtraPorNivel           PV a mais por nível (Anão da Colina: 1)
 * @param semPenalidadeDeArmaduraPesada o deslocamento não cai com armadura pesada (Anão)
 * @param saberes                   os idiomas e as ferramentas que a raça dá
 */
public record Raca(String codigo, String nome, Tamanho tamanho, int deslocamento,
                   Map<Atributo, Integer> bonusDeAtributo,
                   int atributosAEscolher, Set<Atributo> atributosProibidosNaEscolha,
                   Set<Pericia> pericias, int periciasAEscolher,
                   int pvExtraPorNivel, boolean semPenalidadeDeArmaduraPesada, Saberes saberes) {

    public Raca {
        bonusDeAtributo = Map.copyOf(bonusDeAtributo);
        atributosProibidosNaEscolha = Set.copyOf(atributosProibidosNaEscolha);
        pericias = Set.copyOf(pericias);
        saberes = saberes == null ? Saberes.NENHUM : saberes;
    }
}
