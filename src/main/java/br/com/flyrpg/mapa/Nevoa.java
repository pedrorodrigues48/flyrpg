package br.com.flyrpg.mapa;

/**
 * O que a mesa já pode ver do mapa.
 *
 * @param reveladas uma casa por letra, linha por linha: 1 revelada, 0 escondida
 */
public record Nevoa(GradeDoMapa grade, boolean ligada, String reveladas) {

    /** Um retângulo de casas, com os dois cantos dentro e em qualquer ordem. */
    public record Area(int x1, int y1, int x2, int y2) {

        boolean tem(int x, int y) {
            return x >= Math.min(x1, x2) && x <= Math.max(x1, x2) && y >= Math.min(y1, y2) && y <= Math.max(y1, y2);
        }
    }

    public Nevoa {
        int casas = grade.largura() * grade.altura();
        if (reveladas.length() != casas) { // a grade mudou de tamanho: por segurança, tudo volta a ficar escondido
            reveladas = "0".repeat(casas);
        }
    }

    public boolean mostra(int x, int y) {
        return !ligada || (grade.tem(x, y) && reveladas.charAt((int) grade.chave(x, y)) == '1');
    }

    /** Uma ficha grande aparece quando alguma casa dela está à vista. */
    public boolean mostraAlguma(int x, int y, int tamanho) {
        return !ligada || grade.casas(x, y, tamanho).stream().anyMatch(casa -> reveladas.charAt(casa.intValue()) == '1');
    }

    /** @param area null para o mapa inteiro */
    public Nevoa mudar(Area area, boolean revelar) {
        StringBuilder novas = new StringBuilder(reveladas);
        for (int y = 0; y < grade.altura(); y++) {
            for (int x = 0; x < grade.largura(); x++) {
                if (area == null || area.tem(x, y)) {
                    novas.setCharAt((int) grade.chave(x, y), revelar ? '1' : '0');
                }
            }
        }
        return new Nevoa(grade, ligada, novas.toString());
    }
}
