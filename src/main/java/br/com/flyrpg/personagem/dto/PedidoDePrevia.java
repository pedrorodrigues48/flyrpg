package br.com.flyrpg.personagem.dto;

import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.Pericia;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/**
 * O que a pessoa já escolheu na criação. Tudo pode faltar: a prévia responde com o que dá para saber.
 *
 * @param forca           os seis são os valores antes dos bônus da raça
 * @param pericias        as escolhidas da classe e da raça; as que já vêm prontas a API soma
 * @param atributosDaRaca os que ganham +1 por escolha
 */
public record PedidoDePrevia(String raca, String classe, String antecedente,
                             Integer forca, Integer destreza, Integer constituicao,
                             Integer inteligencia, Integer sabedoria, Integer carisma,
                             Set<Pericia> pericias, Set<Atributo> atributosDaRaca) {

    public PedidoDePrevia {
        pericias = pericias == null ? Set.of() : Set.copyOf(pericias);
        atributosDaRaca = atributosDaRaca == null ? Set.of() : Set.copyOf(atributosDaRaca);
    }

    /** Só os que já têm valor. */
    public Map<Atributo, Integer> atributos() {
        Map<Atributo, Integer> valores = new EnumMap<>(Atributo.class);
        por(valores, Atributo.FORCA, forca);
        por(valores, Atributo.DESTREZA, destreza);
        por(valores, Atributo.CONSTITUICAO, constituicao);
        por(valores, Atributo.INTELIGENCIA, inteligencia);
        por(valores, Atributo.SABEDORIA, sabedoria);
        por(valores, Atributo.CARISMA, carisma);
        return valores;
    }

    private static void por(Map<Atributo, Integer> valores, Atributo atributo, Integer valor) {
        if (valor != null) {
            valores.put(atributo, valor);
        }
    }
}
