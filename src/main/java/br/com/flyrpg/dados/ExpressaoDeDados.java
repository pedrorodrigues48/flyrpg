package br.com.flyrpg.dados;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Uma expressão como "2d6+3" ou "1d8+1d6-1", já conferida.
 * Grupos de dados (com sinal) mais um bônus fixo.
 */
public record ExpressaoDeDados(List<GrupoDeDados> grupos, int bonus) {

    public static final int MAX_DADOS_POR_GRUPO = 100;
    public static final int MAX_FACES = 100;
    private static final int MAX_TAMANHO = 100;

    /** Um pedaço tipo "2d6" (sinal +1) ou "-1d4" (sinal -1). */
    public record GrupoDeDados(int sinal, int quantidade, int faces) {
    }

    private static final Pattern EXPRESSAO_INTEIRA =
            Pattern.compile("[+-]?(\\d*d\\d+|\\d+)([+-](\\d*d\\d+|\\d+))*");
    private static final Pattern TERMO =
            Pattern.compile("([+-]?)(?:(\\d*)d(\\d+)|(\\d+))");

    public ExpressaoDeDados {
        grupos = List.copyOf(grupos);
        if (grupos.isEmpty()) {
            throw new IllegalArgumentException("A expressão precisa ter pelo menos um dado");
        }
    }

    /** Lê o texto que o jogador digitou. Recusa qualquer coisa fora do formato. */
    public static ExpressaoDeDados ler(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Expressão vazia");
        }
        String limpo = texto.replace(" ", "").toLowerCase(Locale.ROOT);
        if (limpo.length() > MAX_TAMANHO || !EXPRESSAO_INTEIRA.matcher(limpo).matches()) {
            throw new IllegalArgumentException("Expressão inválida: " + texto);
        }

        List<GrupoDeDados> grupos = new ArrayList<>();
        int bonus = 0;
        Matcher termo = TERMO.matcher(limpo);
        while (termo.find()) {
            int sinal = "-".equals(termo.group(1)) ? -1 : 1;
            if (termo.group(4) != null) {
                bonus += sinal * Integer.parseInt(termo.group(4));
            } else {
                int quantidade = termo.group(2).isEmpty() ? 1 : Integer.parseInt(termo.group(2));
                int faces = Integer.parseInt(termo.group(3));
                validarGrupo(quantidade, faces, texto);
                grupos.add(new GrupoDeDados(sinal, quantidade, faces));
            }
        }
        return new ExpressaoDeDados(grupos, bonus);
    }

    /** Quantos d20 a expressão tem no total. */
    public int quantidadeDeD20() {
        return grupos.stream()
                .filter(g -> g.faces() == 20)
                .mapToInt(GrupoDeDados::quantidade)
                .sum();
    }

    /** Texto no formato padrão: "2d6+3". */
    @Override
    public String toString() {
        StringBuilder texto = new StringBuilder();
        for (GrupoDeDados grupo : grupos) {
            if (grupo.sinal() < 0) {
                texto.append('-');
            } else if (!texto.isEmpty()) {
                texto.append('+');
            }
            texto.append(grupo.quantidade()).append('d').append(grupo.faces());
        }
        if (bonus > 0) {
            texto.append('+').append(bonus);
        } else if (bonus < 0) {
            texto.append(bonus);
        }
        return texto.toString();
    }

    private static void validarGrupo(int quantidade, int faces, String texto) {
        if (quantidade < 1 || quantidade > MAX_DADOS_POR_GRUPO) {
            throw new IllegalArgumentException(
                    "Quantidade de dados deve ficar entre 1 e 100 em: " + texto);
        }
        if (faces < 2 || faces > MAX_FACES) {
            throw new IllegalArgumentException(
                    "O dado deve ter entre 2 e 100 faces em: " + texto);
        }
    }
}
