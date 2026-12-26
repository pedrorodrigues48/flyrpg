package br.com.flyrpg.regras.op;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Os cinco atributos do agente. */
public record Atributos(int agilidade, int forca, int intelecto, int presenca, int vigor) {

    /** Todos começam em 1, com 4 pontos para distribuir: a soma é sempre esta. */
    public static final int SOMA_NA_CRIACAO = 9;
    public static final int MAXIMO_NA_CRIACAO = 3;
    public static final int MAXIMO = 5;

    public int de(Atributo atributo) {
        return switch (atributo) {
            case AGILIDADE -> agilidade;
            case FORCA -> forca;
            case INTELECTO -> intelecto;
            case PRESENCA -> presenca;
            case VIGOR -> vigor;
        };
    }

    public Atributos mais(Atributo qual, int quanto) {
        return new Atributos(
                agilidade + (qual == Atributo.AGILIDADE ? quanto : 0),
                forca + (qual == Atributo.FORCA ? quanto : 0),
                intelecto + (qual == Atributo.INTELECTO ? quanto : 0),
                presenca + (qual == Atributo.PRESENCA ? quanto : 0),
                vigor + (qual == Atributo.VIGOR ? quanto : 0));
    }

    /** Quantos pontos ainda dá para pôr. Baixar um atributo a 0 devolve 1 ponto. */
    public int pontosQueSobram() {
        return SOMA_NA_CRIACAO - Arrays.stream(Atributo.values()).mapToInt(this::de).sum();
    }

    /** Os problemas de uma distribuição de criação; vazia se está certa. */
    public List<String> errosDaCriacao() {
        List<String> erros = new ArrayList<>();
        int zerados = 0;
        for (Atributo a : Atributo.values()) {
            int valor = de(a);
            if (valor < 0 || valor > MAXIMO_NA_CRIACAO) {
                erros.add(a.nome() + " fica entre 0 e " + MAXIMO_NA_CRIACAO + " na criação");
            }
            zerados += valor == 0 ? 1 : 0;
        }
        if (zerados > 1) {
            erros.add("Só um atributo pode ficar em 0");
        }
        int sobram = pontosQueSobram();
        if (sobram > 0) {
            erros.add(sobram == 1 ? "Falta distribuir 1 ponto de atributo" : "Falta distribuir " + sobram + " pontos de atributo");
        } else if (sobram < 0) {
            erros.add(sobram == -1 ? "Passou 1 ponto de atributo" : "Passaram " + -sobram + " pontos de atributo");
        }
        return erros;
    }
}
