package br.com.flyrpg.regras.dnd5e;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Como o jogador quer ver o peso. Por dentro o FlyRPG guarda tudo em libras, como o SRD.
 * Pra quilos usa a conversão dos livros em português: 1 lb = 0,5 kg (números redondos
 * em vez dos 0,4536 exatos).
 */
public enum UnidadeDePeso {
    KG("kg", 0.5),
    LB("lb", 1.0);

    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private final String sigla;
    private final double porLibra;

    UnidadeDePeso(String sigla, double porLibra) {
        this.sigla = sigla;
        this.porLibra = porLibra;
    }

    public String sigla() {
        return sigla;
    }

    /** Libras (como está guardado) → esta unidade. */
    public double deLibras(double libras) {
        return libras * porLibra;
    }

    /** Esta unidade (como o jogador digitou) → libras, pra guardar. */
    public double paraLibras(double valor) {
        return valor / porLibra;
    }

    /** Pronto pra mostrar: "27,5 kg", "55 lb", "0,13 kg". */
    public String formatar(double libras) {
        DecimalFormat formato = new DecimalFormat("0.##", DecimalFormatSymbols.getInstance(PT_BR));
        return formato.format(deLibras(libras)) + " " + sigla;
    }
}
