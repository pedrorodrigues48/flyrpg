package br.com.flyrpg.personagem.dto;

import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.Ficha.ValorDeAtributo;
import br.com.flyrpg.regras.dnd5e.Pericia;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A ficha de um personagem que ainda não existe, com o que já dá para calcular.
 *
 * @param bonusDaRaca  o que a raça soma, com os +1 à escolha
 * @param atributos    já com a raça; só os que têm valor, e só depois de escolher raça e classe
 * @param numeros      null enquanto faltar raça, classe ou algum atributo
 * @param deslocamento em pés; null sem raça
 * @param salvaguardas em que a classe dá proficiência
 * @param pericias     em que ele tem proficiência; o valor é null enquanto faltar o atributo dela
 * @param ganhos       o que a classe dá no nível 1
 */
public record PreviaDto(Map<Atributo, Integer> bonusDaRaca, Map<Atributo, ValorDeAtributo> atributos, Numeros numeros,
                        Integer deslocamento, Set<Atributo> salvaguardas, List<PericiaDaPrevia> pericias,
                        List<String> ganhos) {

    /** @param classeDeArmadura sem armadura: o equipamento só é vestido depois */
    public record Numeros(int pvMaximo, int classeDeArmadura, int iniciativa, int percepcaoPassiva,
                          int bonusDeProficiencia) {
    }

    public record PericiaDaPrevia(Pericia pericia, Integer valor) {
    }
}
