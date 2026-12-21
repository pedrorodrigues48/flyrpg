package br.com.flyrpg.campanha;

import java.security.SecureRandom;
import java.util.Locale;

/**
 * O código de convite: 8 caracteres fáceis de ditar na mesa, sem 0/O nem 1/I/L.
 * Sorteado com SecureRandom para ninguém adivinhar o da campanha dos outros.
 */
public final class CodigoDeConvite {

    static final String LETRAS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    static final int TAMANHO = 8;
    private static final SecureRandom SORTEIO = new SecureRandom();

    private CodigoDeConvite() {
    }

    public static String novo() {
        StringBuilder codigo = new StringBuilder(TAMANHO);
        for (int i = 0; i < TAMANHO; i++) {
            codigo.append(LETRAS.charAt(SORTEIO.nextInt(LETRAS.length())));
        }
        return codigo.toString();
    }

    /** O que a pessoa digitou, do jeito que o banco guarda. */
    public static String arrumar(String digitado) {
        return digitado.strip().toUpperCase(Locale.ROOT);
    }
}
