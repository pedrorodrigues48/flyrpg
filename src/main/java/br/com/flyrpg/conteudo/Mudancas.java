package br.com.flyrpg.conteudo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** O que mudou entre duas versões do mesmo conteúdo, campo a campo, em português. */
public final class Mudancas {

    /**
     * @param campo  onde mudou: "Arma › Dano"
     * @param antes  vazio quando não existia
     * @param depois vazio quando foi tirado
     */
    public record Mudanca(String campo, String antes, String depois) {
    }

    /** Os nomes dos campos que não ficam certos só separando as palavras. */
    private static final Map<String, String> NOMES = Map.ofEntries(
            Map.entry("descricao", "Descrição"), Map.entry("preco", "Preço"), Map.entry("magico", "Item mágico"),
            Map.entry("caBase", "CA"), Map.entry("classeDeArmadura", "CA"), Map.entry("pv", "PV"), Map.entry("nd", "ND"),
            Map.entry("pesoEmLibras", "Peso (lb)"), Map.entry("aDistancia", "À distância"),
            Map.entry("danoVersatil", "Dano com as duas mãos"), Map.entry("forcaMinima", "FOR mínima"),
            Map.entry("duracao", "Duração"), Map.entry("concentracao", "Concentração"),
            Map.entry("emCirculosMaiores", "Em círculos maiores"), Map.entry("caracteristicas", "Características"),
            Map.entry("acoes", "Ações"), Map.entry("pericias", "Perícias"), Map.entry("forca", "Força"),
            Map.entry("constituicao", "Constituição"), Map.entry("inteligencia", "Inteligência"), Map.entry("recarga", "Recarga"),
            Map.entry("periciasAEscolher", "Perícias à escolha"), Map.entry("bonusDeAtributo", "Bônus de atributo"),
            Map.entry("nivel", "Nível"), Map.entry("area", "Área"), Map.entry("minimos", "Pré-requisitos"), Map.entry("danoExtra", "Dano a mais"),
            Map.entry("pvExtraPorNivel", "PV a mais por nível"), Map.entry("ativavel", "Precisa ativar"),
            Map.entry("condicoesImunes", "Imune às condições"), Map.entry("percepcaoPassiva", "Percepção passiva"),
            Map.entry("CA", "CA"), Map.entry("PV", "PV"), Map.entry("natacao", "Natação"), Map.entry("escavacao", "Escavação"),
            Map.entry("vd", "VD"), Map.entry("nex", "NEX"), Map.entry("nexImune", "NEX que não se abala"), Map.entry("dt", "DT"),
            Map.entry("intelecto", "Intelecto"), Map.entry("presenca", "Presença"), Map.entry("circulo", "Círculo"), Map.entry("agil", "Ágil"),
            Map.entry("discente", "PE a mais, discente"), Map.entry("verdadeiro", "PE a mais, verdadeiro"), Map.entry("de", "De quem"),
            Map.entry("espacos", "Espaços"), Map.entry("execucao", "Execução"), Map.entry("resistencia", "Resistência"),
            Map.entry("danoComDuasMaos", "Dano com as duas mãos"), Map.entry("margem", "Margem de ameaça"), Map.entry("bonus", "Bônus"),
            Map.entry("saberes", "Idiomas e ferramentas"), Map.entry("municao", "Munição"));

    /** As regras guardam em pés; a pessoa lê em metros. */
    private static final Set<String> EM_PES = Set.of("deslocamento", "voo", "natacao", "escalada", "escavacao", "alcanceLongo");
    private static final double METROS_POR_PE = 0.3;

    /** As palavras das listas do jogo que levam acento e não seguem as terminações de sempre. */
    private static final Map<String, String> ACENTOS = Map.ofEntries(
            Map.entry("forca", "força"), Map.entry("trovao", "trovão"), Map.entry("relampago", "relâmpago"),
            Map.entry("acido", "ácido"), Map.entry("necrotico", "necrótico"), Map.entry("psiquico", "psíquico"),
            Map.entry("energetico", "energético"), Map.entry("medio", "médio"), Map.entry("historia", "história"),
            Map.entry("religiao", "religião"), Map.entry("traco", "traço"), Map.entry("lendaria", "lendária"),
            Map.entry("municao", "munição"), Map.entry("versatil", "versátil"), Map.entry("maos", "mãos"),
            Map.entry("balistico", "balístico"), Map.entry("quimico", "químico"), Map.entry("minusculo", "minúsculo"),
            Map.entry("acao", "ação"), Map.entry("critico", "crítico"), Map.entry("ate", "até"), Map.entry("mao", "mão"));

    private Mudancas() {
    }

    /** Vazio quando nada mudou. Campo vazio, "não", zero e campo que não existe são a mesma coisa. */
    public static List<Mudanca> entre(Map<String, Object> antes, Map<String, Object> depois) {
        List<Mudanca> mudancas = new ArrayList<>();
        comparar("", antes, depois, mudancas);
        return mudancas;
    }

    private static void comparar(String onde, Object antes, Object depois, List<Mudanca> mudancas) {
        if (vazio(antes) && vazio(depois) || igual(antes, depois)) {
            return;
        }
        if (deCampos(antes) || deCampos(depois)) { // o que entrou ou saiu inteiro também aparece campo a campo
            Map<?, ?> um = campos(antes);
            Map<?, ?> outro = campos(depois);
            Set<Object> chaves = new LinkedHashSet<>(um.keySet());
            chaves.addAll(outro.keySet());
            chaves.forEach(chave -> comparar(caminho(onde, String.valueOf(chave)), um.get(chave), outro.get(chave), mudancas));
            return;
        }
        mudancas.add(new Mudanca(onde, escrever(emMetros(onde, antes)), escrever(emMetros(onde, depois))));
    }

    private static Object emMetros(String onde, Object valor) {
        boolean distancia = EM_PES.stream().anyMatch(campo -> onde.endsWith(nomeDe(campo)))
                || onde.endsWith("Alcance") || onde.equals("Área › Tamanho") || onde.contains("› Deslocamento ›");
        return distancia && valor instanceof Number n
                ? new BigDecimal(n.doubleValue() * METROS_POR_PE).setScale(1, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
                        .replace('.', ',') + " m" : valor;
    }

    /** Um grupo de campos, ou uma lista de coisas com nome (ações, características): essas se comparam pelo nome. */
    private static boolean deCampos(Object valor) {
        return valor instanceof Map<?, ?> || valor instanceof List<?> lista && !lista.isEmpty()
                && lista.stream().allMatch(i -> i instanceof Map<?, ?> m && m.get("nome") instanceof String);
    }

    private static Map<?, ?> campos(Object valor) {
        if (valor instanceof Map<?, ?> mapa) {
            return mapa;
        }
        Map<String, Object> porNome = new LinkedHashMap<>();
        if (!deCampos(valor)) {
            return porNome; // este lado não tinha nada
        }
        for (Object item : (List<?>) valor) {
            Map<Object, Object> semNome = new LinkedHashMap<>((Map<?, ?>) item);
            String nome = (String) semNome.remove("nome");
            String chave = nome;
            for (int i = 2; porNome.containsKey(chave); i++) { // duas com o mesmo nome
                chave = nome + " (" + i + ")";
            }
            porNome.put(chave, semNome);
        }
        return porNome;
    }

    private static boolean vazio(Object valor) {
        return valor == null || "".equals(valor) || Boolean.FALSE.equals(valor)
                || valor instanceof Number n && n.doubleValue() == 0
                || valor instanceof List<?> lista && lista.isEmpty()
                || valor instanceof Map<?, ?> mapa && mapa.values().stream().allMatch(Mudancas::vazio);
    }

    private static boolean igual(Object antes, Object depois) {
        if (antes instanceof Number a && depois instanceof Number b) {
            return new BigDecimal(a.toString()).compareTo(new BigDecimal(b.toString())) == 0; // 1 e 1.0
        }
        return antes != null && antes.equals(depois);
    }

    private static String caminho(String onde, String chave) {
        return onde.isEmpty() ? nomeDe(chave) : onde + " › " + nomeDe(chave);
    }

    /** "tipoDeDano" vira "Tipo de dano"; "FOGO" vira "Fogo"; o que já é um nome fica como está. */
    private static String nomeDe(String chave) {
        if (NOMES.containsKey(chave)) {
            return NOMES.get(chave);
        }
        if (chave.matches("[A-Z_ 0-9]+")) {
            return primeiraMaiuscula(palavras(chave));
        }
        return chave.matches("[a-z][A-Za-z]*")
                ? primeiraMaiuscula(chave.replaceAll("([A-Z])", " $1").toLowerCase(Locale.ROOT)) : chave;
    }

    private static String escrever(Object valor) {
        if (vazio(valor) && !(valor instanceof Number)) {
            return "";
        }
        return switch (valor) {
            case Boolean b -> "sim";
            case Number n -> new BigDecimal(n.toString()).stripTrailingZeros().toPlainString().replace('.', ',');
            case List<?> lista -> lista.stream().map(Mudancas::escrever).collect(Collectors.joining(", "));
            case Map<?, ?> mapa -> mapa.entrySet().stream().filter(e -> !vazio(e.getValue()))
                    .map(e -> nomeDe(String.valueOf(e.getKey())) + ": " + escrever(e.getValue())).collect(Collectors.joining("; "));
            default -> valor.toString().matches("[A-Z][A-Z_]{2,}") ? palavras(valor.toString()) : valor.toString();
        };
    }

    private static String palavras(String enumerado) {
        return Stream.of(enumerado.toLowerCase(Locale.ROOT).split("[_ ]")).map(p -> ACENTOS.getOrDefault(p,
                p.replaceAll("cao$", "ção").replaceAll("sao$", "são").replaceAll("encia$", "ência"))).collect(Collectors.joining(" "));
    }

    private static String primeiraMaiuscula(String texto) {
        return texto.substring(0, 1).toUpperCase(Locale.ROOT) + texto.substring(1);
    }
}
