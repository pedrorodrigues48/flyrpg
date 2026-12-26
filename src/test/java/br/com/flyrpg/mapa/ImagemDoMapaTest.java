package br.com.flyrpg.mapa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.retrato.ImagemInvalidaException;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

/** A névoa tem que valer no arquivo, não só na tela. */
class ImagemDoMapaTest {

    private static final GradeDoMapa GRADE = new GradeDoMapa(10, 5);

    static byte[] branca(int largura, int altura, String formato) throws IOException {
        BufferedImage imagem = new BufferedImage(largura, altura, BufferedImage.TYPE_INT_RGB);
        var pincel = imagem.createGraphics();
        pincel.setColor(Color.WHITE);
        pincel.fillRect(0, 0, largura, altura);
        pincel.dispose();
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        ImageIO.write(imagem, formato, saida);
        return saida.toByteArray();
    }

    /** De 0 (preto) a 255 (branco). */
    static int brilho(BufferedImage imagem, int x, int y) {
        return new Color(imagem.getRGB(x, y)).getGreen();
    }

    static BufferedImage abrir(byte[] bytes) throws IOException {
        return ImageIO.read(new ByteArrayInputStream(bytes));
    }

    @Test
    void soSobraOQueFoiRevelado() throws IOException {
        Nevoa nevoa = new Nevoa(GRADE, true, "").mudar(new Nevoa.Area(4, 3, 2, 1), true); // cantos em qualquer ordem
        BufferedImage doJogador = abrir(ImagemDoMapa.cobrir(branca(400, 200, "png"), nevoa));

        for (int y = 0; y < 200; y++) {
            for (int x = 0; x < 400; x++) {
                boolean revelada = x >= 80 && x < 200 && y >= 40 && y < 160;
                if (!revelada) { // o JPEG borra um pouco a divisa, mas a informação escondida já não estava na conta
                    boolean longeDaDivisa = x < 64 || x >= 216 || y < 24 || y >= 176;
                    assertThat(brilho(doJogador, x, y)).isLessThan(longeDaDivisa ? 3 : 90);
                }
            }
        }
        assertThat(brilho(doJogador, 140, 100)).isGreaterThan(250);
    }

    @Test
    void tudoEscondidoSaiTodoPreto() throws IOException {
        // 403 por 199 não divide certo: nenhum pixel pode escapar entre as casas
        BufferedImage doJogador = abrir(ImagemDoMapa.cobrir(branca(403, 199, "jpg"), new Nevoa(GRADE, true, "")));
        for (int y = 0; y < 199; y++) {
            for (int x = 0; x < 403; x++) {
                assertThat(brilho(doJogador, x, y)).isZero();
            }
        }
    }

    @Test
    void doisMapasQueSoMudamNaParteEscondidaDaoOMesmoArquivo() throws IOException {
        BufferedImage outra = abrir(branca(400, 200, "png"));
        for (int i = 0; i < 40; i++) {
            outra.setRGB(i, i, Color.RED.getRGB()); // um segredo na casa (0,0)
        }
        ByteArrayOutputStream comSegredo = new ByteArrayOutputStream();
        ImageIO.write(outra, "png", comSegredo);
        Nevoa nevoa = new Nevoa(GRADE, true, "").mudar(new Nevoa.Area(1, 0, 9, 4), true);

        assertThat(ImagemDoMapa.cobrir(comSegredo.toByteArray(), nevoa)).isEqualTo(ImagemDoMapa.cobrir(branca(400, 200, "png"), nevoa));
    }

    @Test
    void medeERecusaOQueNaoServe() throws IOException {
        assertThat(ImagemDoMapa.medir(branca(300, 120, "jpg"))).extracting("largura", "altura").containsExactly(300, 120);
        assertThatThrownBy(() -> ImagemDoMapa.medir(branca(3001, 10, "png"))).isInstanceOf(ImagemInvalidaException.class);
        assertThatThrownBy(() -> ImagemDoMapa.medir(new byte[] {(byte) 0x89, 'P', 'N', 'G', 1, 2, 3})).isInstanceOf(ImagemInvalidaException.class);
        assertThatThrownBy(() -> ImagemDoMapa.medir(new byte[] {'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P'}))
                .hasMessageContaining("PNG ou JPEG");
    }

    @Test
    void mudarOTamanhoDaGradeEscondeTudoDeNovo() {
        Nevoa revelada = new Nevoa(GRADE, true, "").mudar(null, true);
        assertThat(revelada.mostra(9, 4)).isTrue();
        assertThat(new Nevoa(new GradeDoMapa(11, 5), true, revelada.reveladas()).reveladas()).doesNotContain("1");
    }

    @Test
    void aFichaGrandeApareceSeUmaCasaDelaEstaAVista() {
        Nevoa nevoa = new Nevoa(GRADE, true, "").mudar(new Nevoa.Area(3, 3, 3, 3), true);
        assertThat(nevoa.mostraAlguma(2, 2, 2)).isTrue();
        assertThat(nevoa.mostraAlguma(1, 1, 2)).isFalse();
        assertThat(new Nevoa(GRADE, false, "").mostraAlguma(1, 1, 2)).isTrue();
    }
}
