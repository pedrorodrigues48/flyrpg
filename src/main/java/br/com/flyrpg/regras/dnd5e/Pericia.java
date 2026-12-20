package br.com.flyrpg.regras.dnd5e;

import java.util.Locale;

/** As 18 perícias do 5e e o atributo de cada uma. */
public enum Pericia {
    ACROBACIA("Acrobacia", Atributo.DESTREZA),
    ARCANISMO("Arcanismo", Atributo.INTELIGENCIA),
    ATLETISMO("Atletismo", Atributo.FORCA),
    ATUACAO("Atuação", Atributo.CARISMA),
    ENGANACAO("Enganação", Atributo.CARISMA),
    FURTIVIDADE("Furtividade", Atributo.DESTREZA),
    HISTORIA("História", Atributo.INTELIGENCIA),
    INTIMIDACAO("Intimidação", Atributo.CARISMA),
    INTUICAO("Intuição", Atributo.SABEDORIA),
    INVESTIGACAO("Investigação", Atributo.INTELIGENCIA),
    LIDAR_COM_ANIMAIS("Lidar com Animais", Atributo.SABEDORIA),
    MEDICINA("Medicina", Atributo.SABEDORIA),
    NATUREZA("Natureza", Atributo.INTELIGENCIA),
    PERCEPCAO("Percepção", Atributo.SABEDORIA),
    PERSUASAO("Persuasão", Atributo.CARISMA),
    PRESTIDIGITACAO("Prestidigitação", Atributo.DESTREZA),
    RELIGIAO("Religião", Atributo.INTELIGENCIA),
    SOBREVIVENCIA("Sobrevivência", Atributo.SABEDORIA);

    private final String nome;
    private final Atributo atributo;

    Pericia(String nome, Atributo atributo) {
        this.nome = nome;
        this.atributo = atributo;
    }

    public String nome() {
        return nome;
    }

    public Atributo atributo() {
        return atributo;
    }

    /** Código usado no banco e na API: "lidar-com-animais". */
    public String codigo() {
        return name().toLowerCase(Locale.ROOT).replace('_', '-');
    }
}
