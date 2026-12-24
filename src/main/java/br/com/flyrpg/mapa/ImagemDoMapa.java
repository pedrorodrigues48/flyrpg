package br.com.flyrpg.mapa;

import br.com.flyrpg.retrato.Imagem;
import br.com.flyrpg.retrato.ImagemInvalidaException;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Iterator;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageInputStream;

/** Mede a imagem do mapa e faz a versão do jogador: um arquivo novo, em que as casas escondidas nem existem. */
public final class ImagemDoMapa {

    public static final int TAMANHO_MAXIMO = 4 * 1024 * 1024;
    /** Em pixels. Aberta, uma imagem ocupa 3 bytes por pixel na memória do servidor. */
    public static final int LADO_MAXIMO = 3000;
    private static final float QUALIDADE = 0.8f;

    /** Uma imagem conferida, com o tamanho em pixels. */
    public record Medida(Imagem imagem, int largura, int altura) {
    }

    private ImagemDoMapa() {
    }

    /** Lê só o cabeçalho: um arquivo pequeno pode dizer que tem milhões de pixels. */
    public static Medida medir(byte[] bytes) {
        Imagem imagem = Imagem.de(bytes, TAMANHO_MAXIMO);
        if (imagem.tipo().equals("image/webp")) {
            throw new ImagemInvalidaException("O mapa aceita PNG ou JPEG"); // o Java não abre WebP, e sem abrir não há névoa
        }
        try (ImageInputStream entrada = ImageIO.createImageInputStream(new ByteArrayInputStream(bytes))) {
            Iterator<ImageReader> leitores = ImageIO.getImageReaders(entrada);
            if (!leitores.hasNext()) {
                throw new ImagemInvalidaException("Não consegui abrir essa imagem");
            }
            ImageReader leitor = leitores.next();
            try {
                leitor.setInput(entrada);
                int largura = leitor.getWidth(0);
                int altura = leitor.getHeight(0);
                if (largura > LADO_MAXIMO || altura > LADO_MAXIMO) {
                    throw new ImagemInvalidaException("O mapa vai até " + LADO_MAXIMO + " pixels de cada lado");
                }
                leitor.read(0); // abre agora: melhor o mestre saber já do que a mesa ficar sem mapa
                return new Medida(imagem, largura, altura);
            } finally {
                leitor.dispose();
            }
        } catch (IOException | RuntimeException e) {
            throw e instanceof ImagemInvalidaException i ? i : new ImagemInvalidaException("Não consegui abrir essa imagem");
        }
    }

    /** A imagem em JPEG com as casas escondidas pintadas de preto antes de gravar: não sobra nada delas no arquivo. */
    public static byte[] cobrir(byte[] original, Nevoa nevoa) {
        try {
            BufferedImage inteira = ImageIO.read(new ByteArrayInputStream(original));
            int largura = inteira.getWidth();
            int altura = inteira.getHeight();
            BufferedImage coberta = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_RGB);
            Graphics2D pincel = coberta.createGraphics();
            pincel.drawImage(inteira, 0, 0, Color.BLACK, null);
            pincel.setColor(Color.BLACK);
            int colunas = nevoa.grade().largura();
            int linhas = nevoa.grade().altura();
            for (int y = 0; y < linhas; y++) {
                for (int x = 0; x < colunas; x++) {
                    if (!nevoa.mostra(x, y)) {
                        // Quando a divisão não é exata, o pixel da divisa fica escondido
                        int esquerda = x * largura / colunas;
                        int cima = y * altura / linhas;
                        int direita = Math.ceilDiv((x + 1) * largura, colunas);
                        int baixo = Math.ceilDiv((y + 1) * altura, linhas);
                        pincel.fillRect(esquerda, cima, direita - esquerda, baixo - cima);
                    }
                }
            }
            pincel.dispose();
            return emJpeg(coberta);
        } catch (IOException e) {
            throw new UncheckedIOException("A imagem do mapa não abre mais", e);
        }
    }

    private static byte[] emJpeg(BufferedImage imagem) throws IOException {
        ImageWriter escritor = ImageIO.getImageWritersByFormatName("jpeg").next();
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        try (var destino = ImageIO.createImageOutputStream(saida)) {
            ImageWriteParam ajustes = escritor.getDefaultWriteParam();
            ajustes.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
            ajustes.setCompressionQuality(QUALIDADE);
            escritor.setOutput(destino);
            escritor.write(null, new IIOImage(imagem, null, null), ajustes);
        } finally {
            escritor.dispose();
        }
        return saida.toByteArray();
    }
}
