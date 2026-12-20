package br.com.flyrpg.regras.dnd5e;

/** Os seis atributos de D&D 5e, com a sigla usada na ficha. */
public enum Atributo {
    FORCA("FOR"),
    DESTREZA("DES"),
    CONSTITUICAO("CON"),
    INTELIGENCIA("INT"),
    SABEDORIA("SAB"),
    CARISMA("CAR");

    private final String sigla;

    Atributo(String sigla) {
        this.sigla = sigla;
    }

    public String sigla() {
        return sigla;
    }
}
