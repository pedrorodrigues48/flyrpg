package br.com.flyrpg.regras.dnd5e.srd;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.SrdDeTeste;
import br.com.flyrpg.conteudo.ArquivoDoSrd;
import br.com.flyrpg.regras.dnd5e.CategoriaDeArma;
import br.com.flyrpg.regras.dnd5e.TreinoComArmas;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

/** As proficiências com armas contra a fonte em inglês. */
class TreinosTest {

    private static final Map<String, String> CLASSES = Map.ofEntries(Map.entry("barbarian", "barbaro"),
            Map.entry("bard", "bardo"), Map.entry("cleric", "clerigo"), Map.entry("druid", "druida"),
            Map.entry("fighter", "guerreiro"), Map.entry("monk", "monge"), Map.entry("paladin", "paladino"),
            Map.entry("ranger", "patrulheiro"), Map.entry("rogue", "ladino"), Map.entry("sorcerer", "feiticeiro"),
            Map.entry("warlock", "bruxo"), Map.entry("wizard", "mago"));

    /** O "index" da fonte, no plural das proficiências, para o nosso código. */
    private static final Map<String, String> ARMAS = SrdDeTeste.catalogo("armas").stream()
            .collect(Collectors.toMap(e -> switch (e.original()) {
                case "crossbow-light" -> "crossbows-light";
                case "crossbow-hand" -> "hand-crossbows";
                default -> e.original() + "s";
            }, ArquivoDoSrd.Entrada::codigo));

    private static TreinoComArmas daFonte(JsonNode proficiencias) {
        Set<CategoriaDeArma> categorias = new HashSet<>();
        Set<String> armas = new HashSet<>();
        for (JsonNode proficiencia : proficiencias) {
            String index = proficiencia.get("index").asString();
            if (index.equals("simple-weapons")) {
                categorias.add(CategoriaDeArma.SIMPLES);
            } else if (index.equals("martial-weapons")) {
                categorias.add(CategoriaDeArma.MARCIAL);
            } else if (ARMAS.containsKey(index)) {
                armas.add(ARMAS.get(index));
            }
        }
        return new TreinoComArmas(categorias, armas);
    }

    @Test
    void asDozeClasses() {
        Map<String, JsonNode> fonte = SrdDeTeste.fonte("Classes");
        assertThat(fonte.keySet()).isEqualTo(CLASSES.keySet());
        fonte.forEach((index, classe) -> assertThat(Treinos.daClasse(CLASSES.get(index))).as(index)
                .isEqualTo(daFonte(classe.get("proficiencies"))));
    }

    @Test
    void oAnaoEOAltoElfo() {
        Map<String, JsonNode> fonte = SrdDeTeste.fonte("Traits");
        assertThat(Treinos.daRaca(Racas.ANAO_DA_COLINA)).isEqualTo(daFonte(fonte.get("dwarven-combat-training").get("proficiencies")));
        assertThat(Treinos.daRaca(Racas.ALTO_ELFO)).isEqualTo(daFonte(fonte.get("elf-weapon-training").get("proficiencies")));
        assertThat(Treinos.daRaca(Racas.HUMANO)).isEqualTo(TreinoComArmas.NENHUM);
    }
}
