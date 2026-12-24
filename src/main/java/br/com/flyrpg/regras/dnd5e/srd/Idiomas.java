package br.com.flyrpg.regras.dnd5e.srd;

import java.util.LinkedHashMap;
import java.util.Map;

/** Os 16 idiomas do SRD 5.1, os comuns primeiro. O SaberesDoSrdTest confere com a fonte. */
public final class Idiomas {

    private static final Map<String, String> NOMES = new LinkedHashMap<>();

    static {
        NOMES.put("comum", "Comum");
        NOMES.put("anao", "Anão");
        NOMES.put("elfico", "Élfico");
        NOMES.put("gigante", "Gigante");
        NOMES.put("gnomico", "Gnômico");
        NOMES.put("goblin", "Goblin");
        NOMES.put("halfling", "Halfling");
        NOMES.put("orc", "Orc");
        NOMES.put("abissal", "Abissal");
        NOMES.put("celestial", "Celestial");
        NOMES.put("draconico", "Dracônico");
        NOMES.put("fala-profunda", "Fala Profunda");
        NOMES.put("infernal", "Infernal");
        NOMES.put("primordial", "Primordial");
        NOMES.put("silvestre", "Silvestre");
        NOMES.put("subcomum", "Subcomum");
    }

    private Idiomas() {
    }

    /** Código → nome. */
    public static Map<String, String> todos() {
        return java.util.Collections.unmodifiableMap(NOMES);
    }
}
