package br.com.flyrpg.personagem.dto;

import br.com.flyrpg.regras.dnd5e.Atributos;

/** Os seis valores, como chegam e saem no JSON. */
public record AtributosDto(int forca, int destreza, int constituicao,
                           int inteligencia, int sabedoria, int carisma) {

    public static AtributosDto de(Atributos atributos) {
        return new AtributosDto(atributos.forca(), atributos.destreza(), atributos.constituicao(),
                atributos.inteligencia(), atributos.sabedoria(), atributos.carisma());
    }

    public Atributos paraRegras() {
        return new Atributos(forca, destreza, constituicao, inteligencia, sabedoria, carisma);
    }
}
