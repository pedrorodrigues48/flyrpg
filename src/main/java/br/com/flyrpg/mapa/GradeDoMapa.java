package br.com.flyrpg.mapa;

import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.LongPredicate;

/** A grade do mapa, com a casa (0,0) no canto de cima à esquerda. Cada casa tem 1,5 metro de lado. */
public record GradeDoMapa(int largura, int altura) {

    public static final int MINIMO = 5;
    public static final int MAXIMO = 50;
    public static final double METROS_POR_CASA = 1.5;
    public static final GradeDoMapa PADRAO = new GradeDoMapa(20, 15);

    public GradeDoMapa {
        if (largura < MINIMO || largura > MAXIMO || altura < MINIMO || altura > MAXIMO) {
            throw new RegraVioladaException(List.of("O mapa vai de " + MINIMO + " a " + MAXIMO + " casas de cada lado"));
        }
    }

    /** A grade com casas quadradas em cima de uma imagem: a pessoa escolhe as colunas e as linhas saem da proporção. */
    public static GradeDoMapa paraImagem(int colunas, int larguraEmPixels, int alturaEmPixels) {
        int linhas = (int) Math.round((double) colunas * alturaEmPixels / larguraEmPixels);
        return new GradeDoMapa(colunas, Math.clamp(linhas, MINIMO, MAXIMO));
    }

    public boolean tem(int x, int y) {
        return x >= 0 && x < largura && y >= 0 && y < altura;
    }

    public void conferir(int x, int y) {
        if (!tem(x, y)) {
            throw new IllegalArgumentException(
                    "Essa casa está fora do mapa (coluna 0 a " + (largura - 1) + ", linha 0 a " + (altura - 1) + ")");
        }
    }

    /** As casas de uma ficha, a partir da do canto de cima à esquerda. As que passam da borda não contam. */
    public List<Long> casas(int x, int y, int tamanho) {
        List<Long> casas = new ArrayList<>();
        for (int linha = y; linha < y + tamanho; linha++) {
            for (int coluna = x; coluna < x + tamanho; coluna++) {
                if (tem(coluna, linha)) {
                    casas.add(chave(coluna, linha));
                }
            }
        }
        return casas;
    }

    /** O primeiro lugar em que a ficha cabe, lendo da esquerda para a direita e de cima para baixo. */
    public Optional<int[]> primeiraLivre(int tamanho, LongPredicate livre) {
        for (int y = 0; y + tamanho <= altura; y++) {
            for (int x = 0; x + tamanho <= largura; x++) {
                if (casas(x, y, tamanho).stream().allMatch(livre::test)) {
                    return Optional.of(new int[] {x, y});
                }
            }
        }
        return Optional.empty();
    }

    public long chave(int x, int y) {
        return (long) y * largura + x;
    }
}
