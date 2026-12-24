package br.com.flyrpg.tabela;

import br.com.flyrpg.dados.ExpressaoDeDados;
import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.dados.Rolador;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Uma tabela de sorteio, um resultado por linha. A linha pode começar com a faixa do dado ("1-3: ladrões"); se uma
 * começa, todas começam, sem buraco. O que estiver entre colchetes é rolado: "[2d4] lobos".
 */
public record TabelaAleatoria(List<Linha> linhas) {

    public static final int LINHAS_NO_MAXIMO = 200;
    private static final int FACES_NO_MAXIMO = 1000;

    private static final Pattern FAIXA = Pattern.compile("(\\d{1,4})(?:\\s*[-–]\\s*(\\d{1,4}))?\\s*:\\s*(\\S.*)");
    private static final Pattern DADOS = Pattern.compile("\\[([0-9dD+\\- ]{1,20})]");

    public record Linha(int de, int ate, String texto) {
    }

    /** @param dado o que caiu no dado da tabela */
    public record Sorteado(int dado, int faces, String texto) {
    }

    public static TabelaAleatoria ler(String texto) {
        List<String> escritas = texto == null ? List.of() : texto.lines().map(String::strip).filter(l -> !l.isEmpty()).toList();
        if (escritas.isEmpty()) {
            throw new RegraVioladaException(List.of("Escreva pelo menos um resultado"));
        }
        if (escritas.size() > LINHAS_NO_MAXIMO) {
            throw new RegraVioladaException(List.of("A tabela pode ter até " + LINHAS_NO_MAXIMO + " resultados"));
        }
        boolean comFaixa = FAIXA.matcher(escritas.getFirst()).matches();
        List<Linha> linhas = new ArrayList<>();
        int proximo = 1;
        for (String escrita : escritas) {
            Linha linha = comFaixa ? comFaixa(escrita, proximo) : new Linha(proximo, proximo, escrita);
            conferirDados(linha.texto());
            linhas.add(linha);
            proximo = linha.ate() + 1;
        }
        return new TabelaAleatoria(linhas);
    }

    public int faces() {
        return linhas.getLast().ate();
    }

    public Sorteado sortear(FonteAleatoria fonte) {
        int dado = fonte.rolar(faces());
        Linha linha = linhas.stream().filter(l -> dado >= l.de() && dado <= l.ate()).findFirst().orElseThrow();
        Rolador rolador = new Rolador(fonte);
        String texto = DADOS.matcher(linha.texto()).replaceAll(m -> String.valueOf(rolador.rolar(m.group(1)).total()));
        return new Sorteado(dado, faces(), texto);
    }

    private static Linha comFaixa(String escrita, int proximo) {
        Matcher partes = FAIXA.matcher(escrita);
        if (!partes.matches()) {
            throw new RegraVioladaException(List.of("A primeira linha tem número do dado, então todas precisam ter: \""
                    + cortar(escrita) + "\""));
        }
        int de = Integer.parseInt(partes.group(1));
        int ate = partes.group(2) == null ? de : Integer.parseInt(partes.group(2));
        if (de != proximo) {
            throw new RegraVioladaException(List.of("\"" + cortar(escrita) + "\" deveria começar no " + proximo));
        }
        if (ate < de || ate > FACES_NO_MAXIMO) {
            throw new RegraVioladaException(List.of("A faixa de \"" + cortar(escrita) + "\" não vale"));
        }
        return new Linha(de, ate, partes.group(3));
    }

    /** Dado errado tem que aparecer ao salvar, não no meio da sessão. */
    private static void conferirDados(String texto) {
        Matcher dados = DADOS.matcher(texto);
        while (dados.find()) {
            try {
                ExpressaoDeDados.ler(dados.group(1));
            } catch (IllegalArgumentException e) {
                throw new RegraVioladaException(List.of("Não entendi o dado [" + dados.group(1) + "]"));
            }
        }
    }

    private static String cortar(String texto) {
        return texto.length() <= 40 ? texto : texto.substring(0, 40) + "...";
    }
}
