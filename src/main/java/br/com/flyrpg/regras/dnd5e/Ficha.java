package br.com.flyrpg.regras.dnd5e;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Set;

/**
 * A ficha pronta, com todas as contas feitas. É o que a tela mostra.
 *
 * @param bonusNoAtaqueDeMagia o que os efeitos somam ao ataque com magia, além da conta da classe
 * @param bonusNaCdDeMagia     o que os efeitos somam à CD das magias
 */
public record Ficha(int nivel, int bonusDeProficiencia,
                    Map<Atributo, ValorDeAtributo> atributos,
                    Map<Atributo, Bonus> salvaguardas,
                    Map<Pericia, Bonus> pericias,
                    int percepcaoPassiva, int iniciativa, int classeDeArmadura,
                    int pvMaximo, int deslocamento, boolean desvantagemEmFurtividade,
                    Set<TipoDeDano> resistencias, int bonusNoAtaqueDeMagia, int bonusNaCdDeMagia) {

    /** @param teste o que soma num teste deste atributo: o modificador e, para alguns, metade da proficiência */
    public record ValorDeAtributo(int valor, int modificador, int teste) {
    }

    /** Um bônus de rolagem (perícia ou salvaguarda) e de onde ele vem. */
    public record Bonus(int valor, boolean proficiente, boolean especialista) {
    }

    public Ficha {
        atributos = Collections.unmodifiableMap(new EnumMap<>(atributos));
        salvaguardas = Collections.unmodifiableMap(new EnumMap<>(salvaguardas));
        pericias = Collections.unmodifiableMap(new EnumMap<>(pericias));
    }

    /** Os seis valores, já com os efeitos. */
    public Atributos valores() {
        return new Atributos(valor(Atributo.FORCA), valor(Atributo.DESTREZA), valor(Atributo.CONSTITUICAO),
                valor(Atributo.INTELIGENCIA), valor(Atributo.SABEDORIA), valor(Atributo.CARISMA));
    }

    private int valor(Atributo atributo) {
        return atributos.get(atributo).valor();
    }

    public int modificador(Atributo atributo) {
        return atributos.get(atributo).modificador();
    }

    public int pericia(Pericia pericia) {
        return pericias.get(pericia).valor();
    }

    public int salvaguarda(Atributo atributo) {
        return salvaguardas.get(atributo).valor();
    }
}
