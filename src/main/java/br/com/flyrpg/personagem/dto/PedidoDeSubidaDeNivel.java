package br.com.flyrpg.personagem.dto;

import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.AumentoDeAtributo;
import br.com.flyrpg.regras.dnd5e.MetodoDePv;
import br.com.flyrpg.regras.dnd5e.PedidoDeSubida;
import java.util.Map;

/**
 * O JSON de POST /api/personagens/{id}/subir-de-nivel.
 *
 * @param metodoDePv MEDIA (metade do dado + 1) ou ROLAGEM (o servidor rola o dado de vida)
 * @param aumento    só nos níveis de aumento de atributo: { "FORCA": 2 } ou { "FORCA": 1, "CONSTITUICAO": 1 }
 */
public record PedidoDeSubidaDeNivel(MetodoDePv metodoDePv, Map<Atributo, Integer> aumento) {

    public PedidoDeSubida paraRegras() {
        AumentoDeAtributo aumentoDasRegras = aumento == null || aumento.isEmpty()
                ? null
                : new AumentoDeAtributo(aumento);
        return new PedidoDeSubida(metodoDePv, aumentoDasRegras);
    }
}
