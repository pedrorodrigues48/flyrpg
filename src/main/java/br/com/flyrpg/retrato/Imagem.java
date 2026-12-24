package br.com.flyrpg.retrato;

import java.util.Arrays;

/**
 * Uma imagem enviada para retrato. O tipo vem dos primeiros bytes do arquivo,
 * não do que o navegador diz: assim ninguém guarda outra coisa fingindo ser imagem.
 *
 * @param tipo  o tipo de verdade (image/png, image/jpeg ou image/webp)
 * @param bytes o arquivo
 */
public record Imagem(String tipo, byte[] bytes) {

    /** 512 KB: sobra para um retrato de 512 px. A tela reduz a foto antes de enviar. */
    public static final int TAMANHO_MAXIMO = 512 * 1024;

    public static Imagem de(byte[] bytes) {
        return de(bytes, TAMANHO_MAXIMO);
    }

    public static Imagem de(byte[] bytes, int tamanhoMaximo) {
        if (bytes == null || bytes.length == 0) {
            throw new ImagemInvalidaException("Envie uma imagem");
        }
        if (bytes.length > tamanhoMaximo) {
            throw new ImagemInvalidaException("A imagem passa de " + (tamanhoMaximo < 1024 * 1024
                    ? tamanhoMaximo / 1024 + " KB" : tamanhoMaximo / (1024 * 1024) + " MB") + ". Use uma menor");
        }
        return new Imagem(tipoPelosBytes(bytes), bytes);
    }

    private static String tipoPelosBytes(byte[] b) {
        if (comeca(b, 0, 0x89, 'P', 'N', 'G')) {
            return "image/png";
        }
        if (comeca(b, 0, 0xFF, 0xD8, 0xFF)) {
            return "image/jpeg";
        }
        if (comeca(b, 0, 'R', 'I', 'F', 'F') && comeca(b, 8, 'W', 'E', 'B', 'P')) {
            return "image/webp";
        }
        throw new ImagemInvalidaException("Use uma imagem PNG, JPEG ou WebP");
    }

    private static boolean comeca(byte[] b, int inicio, int... esperado) {
        if (b.length < inicio + esperado.length) {
            return false;
        }
        for (int i = 0; i < esperado.length; i++) {
            if ((b[inicio + i] & 0xFF) != esperado[i]) {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean equals(Object outro) {
        return outro instanceof Imagem i && tipo.equals(i.tipo) && Arrays.equals(bytes, i.bytes);
    }

    @Override
    public int hashCode() {
        return 31 * tipo.hashCode() + Arrays.hashCode(bytes);
    }

    @Override
    public String toString() {
        return "Imagem[" + tipo + ", " + bytes.length + " bytes]";
    }
}
