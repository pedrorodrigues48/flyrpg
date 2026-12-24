package br.com.flyrpg.nivel.dto;

import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.AumentoDeAtributo;
import br.com.flyrpg.regras.dnd5e.MetodoDePv;
import br.com.flyrpg.regras.dnd5e.Pericia;
import java.util.Map;
import java.util.Set;

/**
 * O JSON de POST /api/personagens/{id}/subir-de-nivel.
 *
 * @param metodoDePv MEDIA (metade do dado + 1) ou ROLAGEM (o servidor rola o dado de vida)
 * @param aumento    só nos níveis de aumento de atributo: { "FORCA": 2 } ou { "FORCA": 1, "CONSTITUICAO": 1 }
 * @param talento    o código de um talento, no lugar do aumento
 * @param classe     o código da classe em que sobe; sem ele, a primeira
 * @param pericias   as que a classe nova deixa escolher
 */
public record PedidoDeSubidaDeNivel(MetodoDePv metodoDePv, Map<Atributo, Integer> aumento, String talento,
                                    String classe, Set<Pericia> pericias) {

    public AumentoDeAtributo aumentoDasRegras() {
        return aumento == null || aumento.isEmpty() ? null : new AumentoDeAtributo(aumento);
    }
}
