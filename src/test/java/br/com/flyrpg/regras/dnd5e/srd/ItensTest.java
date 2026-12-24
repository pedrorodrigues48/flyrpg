package br.com.flyrpg.regras.dnd5e.srd;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.SrdDeTeste;
import br.com.flyrpg.conteudo.ArquivoDoSrd.Entrada;
import br.com.flyrpg.regras.dnd5e.Armadura;
import br.com.flyrpg.regras.dnd5e.Efeito;
import br.com.flyrpg.regras.dnd5e.GrupoDeItem;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.ItemMagico;
import br.com.flyrpg.regras.dnd5e.ItemMagico.Raridade;
import br.com.flyrpg.regras.dnd5e.ItemNoInventario;
import br.com.flyrpg.regras.dnd5e.Moeda;
import br.com.flyrpg.regras.dnd5e.Preco;
import br.com.flyrpg.regras.dnd5e.PropriedadeDeArma;
import br.com.flyrpg.regras.dnd5e.TipoDeDano;
import br.com.flyrpg.regras.dnd5e.TipoDeEfeito;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

/** Os equipamentos e os itens mágicos do catálogo contra a fonte em inglês. */
class ItensTest {

    private static final Map<String, JsonNode> FONTE = SrdDeTeste.fonte("Equipment");
    private static final Map<String, JsonNode> FONTE_MAGICA = SrdDeTeste.fonte("Magic-Items");
    private static final List<Entrada> EQUIPAMENTOS = SrdDeTeste.catalogo("equipamentos");
    private static final List<Entrada> MAGICOS = SrdDeTeste.catalogo("itens-magicos");
    private static final Map<String, Item> TODOS = Stream.of(SrdDeTeste.catalogo("armas"), EQUIPAMENTOS, MAGICOS)
            .flatMap(List::stream).collect(Collectors.toMap(Entrada::codigo, e -> SrdDeTeste.regra(e, Item.class)));
    private static final Map<String, List<Efeito>> EFEITOS = MAGICOS.stream()
            .collect(Collectors.toMap(Entrada::codigo, Entrada::efeitos));

    private static Item item(String codigo) {
        Item item = TODOS.get(codigo);
        assertThat(item).as(codigo).isNotNull();
        return item;
    }

    @Test
    void saoTodosOsDaFonteSemRepetir() {
        List<String> semArmas = FONTE.values().stream()
                .filter(n -> !n.at("/equipment_category/index").asString().equals("weapon"))
                .map(n -> n.get("index").asString()).toList();
        assertThat(EQUIPAMENTOS).extracting(Entrada::original).containsExactlyInAnyOrderElementsOf(semArmas).hasSize(200);
        assertThat(MAGICOS).extracting(Entrada::original).containsExactlyInAnyOrderElementsOf(FONTE_MAGICA.keySet()).hasSize(362);
        // O toMap de cima já para se um código se repetir
        assertThat(TODOS).hasSize(37 + 200 + 362);
        assertThat(MAGICOS).extracting(Entrada::nome).doesNotHaveDuplicates();
        assertThat(EQUIPAMENTOS).extracting(Entrada::nome).doesNotHaveDuplicates();
    }

    /** Os que já existiam continuam com o mesmo código, peso, preço e CA: os personagens guardam o código. */
    @Test
    void osItensQueOsPersonagensJaUsamNaoMudaram() {
        for (Item antigo : Equipamentos.todos()) {
            Item novo = item(antigo.codigo());
            assertThat(novo.pesoEmLibras()).as(antigo.nome()).isEqualTo(antigo.pesoEmLibras());
            assertThat(novo.preco()).as(antigo.nome()).isEqualTo(antigo.preco());
        }
        for (Armadura antiga : Armaduras.todas()) {
            Armadura nova = item(antiga.codigo()).comoArmadura();
            assertThat(nova).as(antiga.nome()).isEqualTo(antiga);
        }
    }

    @Test
    void osNumerosDosEquipamentosSaoOsDaFonte() {
        for (Entrada entrada : EQUIPAMENTOS) {
            JsonNode original = FONTE.get(entrada.original());
            Item item = item(entrada.codigo());

            assertThat(item.preco().quantidade()).as(entrada.nome()).isEqualTo(original.at("/cost/quantity").asInt());
            assertThat(item.preco().moeda()).as(entrada.nome()).isEqualTo(moeda(original.at("/cost/unit").asString()));
            assertThat(item.conteudo()).as(entrada.nome()).hasSize(original.path("contents").size());
            if (item.conteudo().isEmpty()) {
                assertThat(item.pesoEmLibras()).as(entrada.nome()).isEqualTo(original.path("weight").asDouble(0));
            } else {
                double soma = item.conteudo().stream().mapToDouble(c -> item(c.codigo()).pesoEmLibras() * c.quantidade()).sum();
                assertThat(item.pesoEmLibras()).as(entrada.nome()).isEqualTo(soma);
            }
            JsonNode ca = original.path("armor_class");
            assertThat(item.armadura() == null).as(entrada.nome()).isEqualTo(ca.isMissingNode());
            if (item.armadura() != null) {
                assertThat(item.armadura().caBase()).as(entrada.nome()).isEqualTo(ca.get("base").asInt());
                assertThat(item.armadura().forcaMinima()).as(entrada.nome()).isEqualTo(original.get("str_minimum").asInt());
                assertThat(item.armadura().desvantagemEmFurtividade()).as(entrada.nome())
                        .isEqualTo(original.get("stealth_disadvantage").asBoolean());
            }
        }
    }

    private static Moeda moeda(String unidade) {
        return switch (unidade) {
            case "cp" -> Moeda.PC;
            case "sp" -> Moeda.PP;
            case "gp" -> Moeda.PO;
            default -> throw new AssertionError(unidade);
        };
    }

    @Test
    void aRaridadeASintoniaEAsVersoesSaoAsDaFonte() {
        Map<String, Raridade> raridades = Map.of("Common", Raridade.COMUM, "Uncommon", Raridade.INCOMUM, "Rare", Raridade.RARO,
                "Very Rare", Raridade.MUITO_RARO, "Legendary", Raridade.LENDARIO, "Artifact", Raridade.ARTEFATO,
                "Varies", Raridade.VARIA);
        Map<String, String> codigos = MAGICOS.stream().collect(Collectors.toMap(Entrada::original, Entrada::codigo));
        for (Entrada entrada : MAGICOS) {
            JsonNode original = FONTE_MAGICA.get(entrada.original());
            ItemMagico magico = item(entrada.codigo()).magico();

            assertThat(magico.raridade()).as(entrada.nome()).isEqualTo(raridades.get(original.at("/rarity/name").asString()));
            assertThat(magico.sintonia() != null).as(entrada.nome())
                    .isEqualTo(original.at("/desc/0").asString().contains("requires attunement"));
            assertThat(magico.variantes()).as(entrada.nome()).containsExactlyInAnyOrderElementsOf(
                    original.get("variants").valueStream().map(v -> codigos.get(v.get("index").asString())).toList());
            assertThat(magico.bases()).as(entrada.nome()).allSatisfy(ItensTest::item);
            assertThat(item(entrada.codigo()).grupo()).isEqualTo(GrupoDeItem.MAGICO);
        }
    }

    private static final Pattern INGLES = Pattern.compile(
            "\\b(the|you|and|spell|target|creature|with|damage|feet|item|weapon|wearing)\\b", Pattern.CASE_INSENSITIVE);

    @Test
    void todaDescricaoEstaEmPortuguesComOsMesmosDadosECds() {
        Map<Entrada, List<String>> originais = new HashMap<>();
        EQUIPAMENTOS.forEach(e -> originais.put(e, linhas(FONTE.get(e.original()), 0)));
        MAGICOS.forEach(e -> originais.put(e, linhas(FONTE_MAGICA.get(e.original()), 1))); // a primeira linha é o tipo e a raridade
        originais.forEach((entrada, linhas) -> {
            String descricao = item(entrada.codigo()).descricao();
            String ingles = String.join("\n", linhas);
            if (ingles.isBlank()) {
                assertThat(descricao).as(entrada.nome()).isNull();
                return;
            }
            assertThat(descricao).as(entrada.nome()).isNotBlank();
            assertThat(descricao.replace("item", "")).as(entrada.nome()).doesNotContainPattern(INGLES);
            assertThat(achar(descricao, "(\\d+d\\d+)")).as(entrada.nome() + ": dados").isEqualTo(achar(ingles, "(\\d+d\\d+)"));
            assertThat(achar(descricao, "CD (\\d+)")).as(entrada.nome() + ": CD").isEqualTo(achar(ingles, "DC (?:of )?(\\d+)"));
        });
    }

    private static List<String> linhas(JsonNode original, int pular) {
        return original.path("desc").valueStream().skip(pular).map(JsonNode::asString).toList();
    }

    private static List<String> achar(String texto, String padrao) {
        return Pattern.compile(padrao).matcher(texto).results().map(m -> m.group(1)).sorted().toList();
    }

    @Test
    void osEfeitosDosItensSaoValidos() {
        EFEITOS.forEach((codigo, efeitos) -> assertThat(efeitos.stream().flatMap(e -> e.erros().stream()))
                .as(codigo).isEmpty());
        assertThat(EFEITOS.get("manto-da-protecao")).containsExactly(
                new Efeito(TipoDeEfeito.CA, null, 1), new Efeito(TipoDeEfeito.SALVAGUARDA, null, 1));
    }

    /** O bônus que a fonte diz no texto é o que entra na ficha. */
    @Test
    void oBonusDasArmasEOMesmoDoTexto() {
        Pattern bonus = Pattern.compile("\\+(\\d) bonus to (?:the )?attack and damage rolls (?:made )?with (?:this|it|the)");
        List<String> conferidas = new ArrayList<>();
        for (Entrada entrada : MAGICOS) {
            var achado = bonus.matcher(String.join(" ", linhas(FONTE_MAGICA.get(entrada.original()), 1)));
            if (achado.find() && !entrada.efeitos().isEmpty()) {
                int esperado = Integer.parseInt(achado.group(1));
                assertThat(entrada.efeitos()).as(entrada.nome()).contains(new Efeito(TipoDeEfeito.ATAQUE, null, esperado),
                        new Efeito(TipoDeEfeito.DANO, null, esperado));
                conferidas.add(entrada.nome());
            }
        }
        assertThat(conferidas).hasSizeGreaterThan(12);
    }

    @Test
    void todaBaseEscolhidaDaUmItemComNomeQueCabe() {
        for (Entrada entrada : MAGICOS) {
            Item magico = item(entrada.codigo());
            for (String base : magico.magico().bases()) {
                Item feito = magico.feitoDe(item(base));
                assertThat(feito.nome().length()).as(feito.nome()).isLessThanOrEqualTo(ItemNoInventario.TAMANHO_MAXIMO_DO_NOME);
                assertThat(feito.codigo()).isEqualTo(entrada.codigo() + ":" + base);
                assertThat(feito.arma() != null || feito.armadura() != null).as(feito.nome()).isTrue();
                assertThat(feito.pedeBase()).isFalse();
            }
        }
        assertThat(item("arma-1").feitoDe(item("espada-longa")).nome()).isEqualTo("Espada longa +1");
    }

    @Test
    void algunsItensComoNoSrd() {
        assertThat(item("pocao-de-cura").preco()).isEqualTo(Preco.de(50, Moeda.PO));
        assertThat(item("lamina-solar").arma().tipoDeDano()).isEqualTo(TipoDeDano.RADIANTE);
        assertThat(item("lamina-solar").arma().propriedades()).contains(PropriedadeDeArma.ACUIDADE, PropriedadeDeArma.VERSATIL);
        assertThat(item("arma-1").preco()).isNull();
    }
}
