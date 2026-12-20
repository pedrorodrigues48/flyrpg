package br.com.flyrpg.regras.dnd5e;

import java.util.Optional;

/**
 * O que aconteceu ao conjurar.
 *
 * @param magias                as magias do personagem depois (espaço gasto, concentração nova)
 * @param circuloDoEspaco       o círculo do espaço gasto; 0 se não gastou (truque ou ritual)
 * @param concentracaoEncerrada a magia que caiu porque começou outra com concentração, ou null
 */
public record ResultadoDaConjuracao(MagiasDoPersonagem magias, int circuloDoEspaco, String concentracaoEncerrada) {

    public Optional<String> encerrou() {
        return Optional.ofNullable(concentracaoEncerrada);
    }

    public boolean gastouEspaco() {
        return circuloDoEspaco > 0;
    }
}
