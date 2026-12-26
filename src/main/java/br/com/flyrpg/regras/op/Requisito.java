package br.com.flyrpg.regras.op;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Lê o requisito de um poder, escrito como aparece na tela: "Força 2, treinado em Luta ou Pontaria", "NEX 30%",
 * "um poder de Morte" ou o nome de outro poder. O que não entende não bloqueia: fica para o mestre conferir.
 */
public final class Requisito {

    private static final Pattern NEX = Pattern.compile("NEX (\\d+)%");
    private static final Pattern ATRIBUTO = Pattern.compile("(\\p{L}+) (\\d)");
    private static final Pattern TREINO = Pattern.compile("treinado em (.+)");
    private static final Pattern DO_ELEMENTO = Pattern.compile("(um|dois) poder(?:es)? de (\\p{L}+)");

    private Requisito() {
    }

    /** O que falta para escolher; vazia quando pode. */
    public static List<String> oQueFalta(String requisito, Agente agente, Livro livro) {
        if (requisito == null || requisito.isBlank()) {
            return List.of();
        }
        return Arrays.stream(requisito.split(",")).map(String::strip)
                .filter(parte -> !cumpre(parte, agente, livro).orElse(true)).toList();
    }

    /** Vazio quando não dá para conferir sozinho. */
    static Optional<Boolean> cumpre(String parte, Agente agente, Livro livro) {
        Matcher nex = NEX.matcher(parte);
        if (nex.matches()) {
            return Optional.of(Nex.porcento(agente.passo()) >= Integer.parseInt(nex.group(1)));
        }
        Matcher treino = TREINO.matcher(parte);
        if (treino.matches()) {
            return treinado(treino.group(1), agente);
        }
        Matcher doElemento = DO_ELEMENTO.matcher(parte);
        if (doElemento.matches()) {
            String elemento = doElemento.group(2).toUpperCase(Locale.ROOT);
            long tem = agente.poderes().stream().map(p -> livro.poder(p.codigo())).flatMap(Optional::stream)
                    .filter(p -> p.tipo() == Poder.Tipo.PARANORMAL && p.de().contains(elemento)).count();
            return Optional.of(tem >= (doElemento.group(1).equals("um") ? 1 : 2));
        }
        Matcher atributo = ATRIBUTO.matcher(parte);
        if (atributo.matches()) {
            return Arrays.stream(Atributo.values()).filter(a -> a.nome().equalsIgnoreCase(atributo.group(1))).findFirst()
                    .map(a -> agente.atributos().de(a) >= Integer.parseInt(atributo.group(2)));
        }
        // Pelo nome, e não pelo código: o poder pode ser um que alguém criou
        String nome = codigo(parte.replace(" no mesmo elemento", ""));
        List<Poder> comEsseNome = livro.poderes().stream().filter(p -> codigo(p.nome()).equals(nome)).toList();
        return comEsseNome.isEmpty() ? Optional.empty()
                : Optional.of(comEsseNome.stream().anyMatch(p -> agente.temPoder(p.codigo())));
    }

    private static Optional<Boolean> treinado(String quais, Agente agente) {
        boolean qualquer = quais.contains(" ou ");
        List<Optional<Pericia>> pericias = Arrays.stream(quais.split(" ou | e "))
                .map(nome -> Arrays.stream(Pericia.values()).filter(p -> p.nome().equalsIgnoreCase(nome.strip())).findFirst())
                .toList();
        if (pericias.stream().anyMatch(Optional::isEmpty)) {
            return Optional.empty();
        }
        var treinos = pericias.stream().map(p -> agente.treinoEm(p.get()) != Treino.DESTREINADO);
        return Optional.of(qualquer ? treinos.anyMatch(t -> t) : treinos.allMatch(t -> t));
    }

    /** "Proteção Pesada" vira "protecao-pesada". */
    public static String codigo(String nome) {
        return java.text.Normalizer.normalize(nome, java.text.Normalizer.Form.NFD).replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("^-|-$", "");
    }
}
