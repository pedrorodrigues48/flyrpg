package br.com.flyrpg.regras.dnd5e;

import java.util.List;
import java.util.Map;

/** O nível de desafio (ND) de um monstro e o XP que ele vale (tabela do SRD 5.1). */
public final class NivelDeDesafio {

    /** Do mais fraco ao mais forte: 0, 1/8, 1/4, 1/2, 1 a 30. */
    public static final List<String> TODOS = List.of("0", "1/8", "1/4", "1/2", "1", "2", "3", "4", "5", "6", "7", "8",
            "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24", "25", "26",
            "27", "28", "29", "30");

    private static final Map<String, Integer> XP = Map.ofEntries(
            Map.entry("0", 10), Map.entry("1/8", 25), Map.entry("1/4", 50), Map.entry("1/2", 100),
            Map.entry("1", 200), Map.entry("2", 450), Map.entry("3", 700), Map.entry("4", 1_100),
            Map.entry("5", 1_800), Map.entry("6", 2_300), Map.entry("7", 2_900), Map.entry("8", 3_900),
            Map.entry("9", 5_000), Map.entry("10", 5_900), Map.entry("11", 7_200), Map.entry("12", 8_400),
            Map.entry("13", 10_000), Map.entry("14", 11_500), Map.entry("15", 13_000), Map.entry("16", 15_000),
            Map.entry("17", 18_000), Map.entry("18", 20_000), Map.entry("19", 22_000), Map.entry("20", 25_000),
            Map.entry("21", 33_000), Map.entry("22", 41_000), Map.entry("23", 50_000), Map.entry("24", 62_000),
            Map.entry("25", 75_000), Map.entry("26", 90_000), Map.entry("27", 105_000), Map.entry("28", 120_000),
            Map.entry("29", 135_000), Map.entry("30", 155_000));

    private NivelDeDesafio() {
    }

    public static boolean valido(String nd) {
        return XP.containsKey(nd);
    }

    /** O XP que o monstro vale ao ser derrotado. */
    public static int xp(String nd) {
        Integer xp = XP.get(nd);
        if (xp == null) {
            throw new IllegalArgumentException("Nível de desafio desconhecido: " + nd);
        }
        return xp;
    }
}
