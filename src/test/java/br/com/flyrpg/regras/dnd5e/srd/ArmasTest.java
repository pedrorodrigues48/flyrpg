package br.com.flyrpg.regras.dnd5e.srd;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.SrdDeTeste;
import br.com.flyrpg.conteudo.ArquivoDoSrd;
import br.com.flyrpg.regras.dnd5e.Arma;
import br.com.flyrpg.regras.dnd5e.CategoriaDeArma;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.Preco;
import br.com.flyrpg.regras.dnd5e.Moeda;
import br.com.flyrpg.regras.dnd5e.PropriedadeDeArma;
import br.com.flyrpg.regras.dnd5e.TipoDeDano;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

/** As armas do catálogo contra a fonte em inglês. */
class ArmasTest {

    private static final Map<String, JsonNode> FONTE = SrdDeTeste.fonte("Equipment");
    private static final List<ArquivoDoSrd.Entrada> ARMAS = SrdDeTeste.catalogo("armas");

    @Test
    void saoTodasAsArmasDaFonteSemRepetir() {
        List<String> daFonte = FONTE.values().stream()
                .filter(n -> n.at("/equipment_category/index").asString().equals("weapon"))
                .map(n -> n.get("index").asString()).toList();

        assertThat(ARMAS).extracting(ArquivoDoSrd.Entrada::original).containsExactlyInAnyOrderElementsOf(daFonte).hasSize(37);
        assertThat(ARMAS).extracting(ArquivoDoSrd.Entrada::codigo).doesNotHaveDuplicates();
        assertThat(ARMAS).extracting(ArquivoDoSrd.Entrada::nome).doesNotHaveDuplicates();
    }

    @Test
    void osNumerosSaoOsDaFonte() {
        for (ArquivoDoSrd.Entrada entrada : ARMAS) {
            JsonNode original = FONTE.get(entrada.original());
            Item item = SrdDeTeste.regra(entrada, Item.class);
            Arma arma = item.arma();

            assertThat(item.pesoEmLibras()).as(entrada.nome()).isEqualTo(original.path("weight").asDouble(0));
            assertThat(item.preco().quantidade()).as(entrada.nome()).isEqualTo(original.at("/cost/quantity").asInt());
            assertThat(arma.dano()).as(entrada.nome()).isEqualTo(texto(original, "/damage/damage_dice"));
            assertThat(arma.danoVersatil()).as(entrada.nome()).isEqualTo(texto(original, "/two_handed_damage/damage_dice"));
            assertThat(arma.aDistancia()).as(entrada.nome()).isEqualTo(original.get("weapon_range").asString().equals("Ranged"));
            assertThat(arma.categoria() == CategoriaDeArma.SIMPLES).as(entrada.nome())
                    .isEqualTo(original.get("weapon_category").asString().equals("Simple"));
            long propriedades = original.get("properties").valueStream()
                    .filter(p -> !p.get("index").asString().equals("monk")).count();
            assertThat(arma.propriedades()).as(entrada.nome()).hasSize((int) propriedades);
            assertThat(arma.especial() != null).as(entrada.nome()).isEqualTo(original.has("special"));
        }
    }

    private static String texto(JsonNode no, String caminho) {
        JsonNode valor = no.at(caminho);
        return valor.isMissingNode() ? null : valor.asString();
    }

    @Test
    void espadaLongaEArcoLongoComoNoSrd() {
        Item espada = SrdDeTeste.regra("armas", "espada-longa", Item.class);
        assertThat(espada.preco()).isEqualTo(Preco.de(15, Moeda.PO));
        assertThat(espada.arma().dano()).isEqualTo("1d8");
        assertThat(espada.arma().danoVersatil()).isEqualTo("1d10");
        assertThat(espada.arma().tipoDeDano()).isEqualTo(TipoDeDano.CORTANTE);
        assertThat(espada.arma().alcance()).isNull();

        Arma arco = SrdDeTeste.regra("armas", "arco-longo", Item.class).arma();
        assertThat(arco.alcance()).isEqualTo(150);
        assertThat(arco.alcanceLongo()).isEqualTo(600);
        assertThat(arco.propriedades()).containsExactlyInAnyOrder(PropriedadeDeArma.MUNICAO, PropriedadeDeArma.PESADA,
                PropriedadeDeArma.DUAS_MAOS);
    }

    @Test
    void osCodigosQueOsPersonagensJaUsamContinuamValendo() {
        assertThat(ARMAS).extracting(ArquivoDoSrd.Entrada::codigo).contains("adaga", "clava", "maca", "bordao", "lanca",
                "machadinha", "arco-curto", "besta-leve", "espada-curta", "espada-longa", "espada-grande", "rapieira",
                "machado-de-batalha", "machado-grande", "martelo-de-guerra", "arco-longo");
    }
}
