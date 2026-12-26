package br.com.flyrpg.regras.dnd5e;

import java.text.Normalizer;
import java.util.Locale;

/** O código do que o usuário cria sai do nome: "Carta da Tia" vira "proprio-carta-da-tia". */
public final class CodigoProprio {

    /** Nenhum código do SRD começa assim, então os dois nunca se confundem. */
    public static final String PREFIXO = "proprio-";

    private CodigoProprio() {
    }

    public static String de(String nome) {
        String semAcento = Normalizer.normalize(nome.strip(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return PREFIXO + semAcento.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-").replaceAll("(^-|-$)", "");
    }
}
