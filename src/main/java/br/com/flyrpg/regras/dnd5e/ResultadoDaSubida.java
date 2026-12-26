package br.com.flyrpg.regras.dnd5e;

import java.util.List;

/**
 * O que mudou quando o personagem subiu de nível.
 *
 * @param dados               o personagem no nível novo, pronto pra calcular a ficha
 * @param pvDoDado            o que veio do dado de vida (média ou rolagem), sem CON
 * @param pvMaximoAntes       PV máximo no nível anterior
 * @param pvMaximoDepois      PV máximo no nível novo. A diferença já conta a CON, inclusive um aumento de CON agora.
 * @param proficienciaSubiu   se o bônus de proficiência aumentou neste nível
 * @param ganhos              as características novas da classe neste nível
 */
public record ResultadoDaSubida(DadosDaFicha dados, int pvDoDado,
                                int pvMaximoAntes, int pvMaximoDepois,
                                int bonusDeProficiencia, boolean proficienciaSubiu,
                                List<String> ganhos) {

    public ResultadoDaSubida {
        ganhos = List.copyOf(ganhos);
    }

    /** Com a ficha inteira refeita: a característica que chegou neste nível também pode dar PV. */
    public ResultadoDaSubida comPv(int antes, int depois, List<String> novosGanhos) {
        return new ResultadoDaSubida(dados, pvDoDado, antes, depois, bonusDeProficiencia, proficienciaSubiu, novosGanhos);
    }

    public int nivel() {
        return dados.nivel();
    }

    public int pvGanhos() {
        return pvMaximoDepois - pvMaximoAntes;
    }
}
