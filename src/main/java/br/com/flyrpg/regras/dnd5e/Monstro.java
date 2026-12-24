package br.com.flyrpg.regras.dnd5e;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Um monstro do bestiário, com tudo o que o mestre precisa para rodar o combate.
 * Deslocamentos em pés, como no livro (a tela mostra em metros); null é "não tem".
 *
 * @param armadura     de onde vem a CA: "couro, escudo", "armadura natural"
 * @param pv           pontos de vida médios
 * @param dadosDeVida  a fórmula, como "2d8+6"
 * @param paira        se voa parado no ar
 * @param nd           nível de desafio: "0", "1/8", "1/4", "1/2", "1" a "30"
 * @param salvaguardas só as que têm bônus próprio; as outras usam o modificador do atributo
 * @param acoes        texto livre, para quem não separou as ações em habilidades
 */
public record Monstro(String codigo, String nome, String tamanho, String tipo, String alinhamento,
                      int classeDeArmadura, String armadura, int pv, String dadosDeVida,
                      int deslocamento, Integer voo, boolean paira, Integer natacao, Integer escalada, Integer escavacao,
                      Atributos atributos, String nd,
                      Map<Atributo, Integer> salvaguardas, Map<Pericia, Integer> pericias,
                      List<Defesa> defesas, Set<Condicao> condicoesImunes, boolean imuneAExaustao,
                      String sentidos, Integer percepcaoPassiva, String idiomas, String descricao,
                      List<Habilidade> habilidades, String acoes) {

    public static final int MAXIMO_DE_HABILIDADES = 40;

    public Monstro {
        if (nd == null || !NivelDeDesafio.valido(nd)) {
            throw new IllegalArgumentException("Nível de desafio desconhecido: " + nd);
        }
        salvaguardas = salvaguardas == null || salvaguardas.isEmpty()
                ? Map.of() : Collections.unmodifiableMap(new EnumMap<>(salvaguardas));
        pericias = pericias == null || pericias.isEmpty() ? Map.of() : Collections.unmodifiableMap(new EnumMap<>(pericias));
        defesas = defesas == null ? List.of() : List.copyOf(defesas);
        condicoesImunes = condicoesImunes == null || condicoesImunes.isEmpty()
                ? Set.of() : Collections.unmodifiableSet(EnumSet.copyOf(condicoesImunes));
        habilidades = habilidades == null ? List.of() : List.copyOf(habilidades);
    }

    /** O que não faz sentido num monstro criado por alguém, em português; vazio se está certo. */
    public List<String> erros() {
        List<String> erros = new ArrayList<>();
        if (tamanho == null || tamanho.isBlank()) {
            erros.add("Informe o tamanho");
        }
        if (tipo == null || tipo.isBlank()) {
            erros.add("Informe o tipo");
        }
        if (atributos == null) {
            erros.add("Informe os atributos");
        }
        if (classeDeArmadura < 1 || classeDeArmadura > 40) {
            erros.add("A CA vai de 1 a 40");
        }
        if (pv < 1 || pv > 9999) {
            erros.add("O PV vai de 1 a 9999");
        }
        for (Integer valor : java.util.Arrays.asList(deslocamento, voo, natacao, escalada, escavacao)) {
            if (valor != null && (valor < 0 || valor > 500)) {
                erros.add("O deslocamento vai de 0 a 150 m");
                break;
            }
        }
        if (foraDe(salvaguardas.values()) || foraDe(pericias.values())) {
            erros.add("Os bônus de salvaguarda e perícia vão de -10 a +30");
        }
        if (longo(armadura, 200) || longo(sentidos, 200) || longo(idiomas, 200)) {
            erros.add("Armadura, sentidos e idiomas podem ter até 200 caracteres cada");
        }
        if (longo(descricao, 20_000) || longo(acoes, 20_000)) {
            erros.add("Descrição, ações e traços podem ter até 20 mil caracteres");
        }
        if (habilidades.size() > MAXIMO_DE_HABILIDADES) {
            erros.add("Um monstro pode ter até " + MAXIMO_DE_HABILIDADES + " traços e ações");
        }
        habilidades.stream().flatMap(h -> h.erros().stream()).distinct().forEach(erros::add);
        return erros;
    }

    private static boolean foraDe(java.util.Collection<Integer> bonus) {
        return bonus.stream().anyMatch(b -> b == null || b < -10 || b > 30);
    }

    private static boolean longo(String texto, int maximo) {
        return texto != null && texto.length() > maximo;
    }

    public int xp() {
        return NivelDeDesafio.xp(nd);
    }

    /** Regra: quantas casas de 1,5 m de lado uma criatura ocupa no mapa. */
    public static int casasDe(String tamanhoDaCriatura) {
        return switch (tamanhoDaCriatura) {
            case "Grande" -> 2;
            case "Enorme" -> 3;
            case "Imenso" -> 4;
            default -> 1;
        };
    }
}
