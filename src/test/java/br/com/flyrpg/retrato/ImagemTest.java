package br.com.flyrpg.retrato;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ImagemTest {

    static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0};
    static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0};
    static final byte[] WEBP = {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P', 'V', 'P'};

    @Test
    void reconhecePngPelosPrimeirosBytes() {
        assertEquals("image/png", Imagem.de(PNG).tipo());
    }

    @Test
    void reconheceJpeg() {
        assertEquals("image/jpeg", Imagem.de(JPEG).tipo());
    }

    @Test
    void reconheceWebp() {
        assertEquals("image/webp", Imagem.de(WEBP).tipo());
    }

    @Test
    void textoFingindoSerImagemNaoPassa() {
        var erro = assertThrows(ImagemInvalidaException.class, () -> Imagem.de("<script>".getBytes()));
        assertEquals("Use uma imagem PNG, JPEG ou WebP", erro.getMessage());
    }

    @Test
    void arquivoVazioNaoPassa() {
        assertThrows(ImagemInvalidaException.class, () -> Imagem.de(new byte[0]));
    }

    @Test
    void maiorQue512KbNaoPassa() {
        byte[] grande = new byte[Imagem.TAMANHO_MAXIMO + 1];
        System.arraycopy(PNG, 0, grande, 0, PNG.length);

        var erro = assertThrows(ImagemInvalidaException.class, () -> Imagem.de(grande));
        assertEquals("A imagem passa de 512 KB. Use uma menor", erro.getMessage());
    }

    @Test
    void exatamente512KbPassa() {
        byte[] noLimite = new byte[Imagem.TAMANHO_MAXIMO];
        System.arraycopy(PNG, 0, noLimite, 0, PNG.length);

        assertEquals("image/png", Imagem.de(noLimite).tipo());
    }
}
