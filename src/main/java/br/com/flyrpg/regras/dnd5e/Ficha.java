package br.com.flyrpg.regras.dnd5e;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

/** A ficha pronta, com todas as contas feitas. É o que a tela mostra. */
public record Ficha(int nivel, int bonusDeProficiencia,
                    Map<Atributo, ValorDeAtributo> atributos,
                    Map<Atributo, Bonus> salvaguardas,
                    Map<Pericia, Bonus> pericias,
                    int percepcaoPassiva, int iniciativa, int classeDeArmadura,
                    int pvMaximo, int deslocamento, boolean desvantagemEmFurtividade) {

    /** Um atributo: o valor e o modificador. */
    public record ValorDeAtributo(int valor, int modificador) {
    }

    /** Um bônus de rolagem (perícia ou salvaguarda) e de onde ele vem. */
    public record Bonus(int valor, boolean proficiente, boolean especialista) {
    }

    public Ficha {
        atributos = Collections.unmodifiableMap(new EnumMap<>(atributos));
        salvaguardas = Collections.unmodifiableMap(new EnumMap<>(salvaguardas));
        pericias = Collections.unmodifiableMap(new EnumMap<>(pericias));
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
