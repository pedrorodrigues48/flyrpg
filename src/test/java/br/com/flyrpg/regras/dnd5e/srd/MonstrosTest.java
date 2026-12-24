package br.com.flyrpg.regras.dnd5e.srd;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.flyrpg.SrdDeTeste;
import br.com.flyrpg.conteudo.ArquivoDoSrd;
import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.Condicao;
import br.com.flyrpg.regras.dnd5e.Defesa;
import br.com.flyrpg.regras.dnd5e.Habilidade;
import br.com.flyrpg.regras.dnd5e.Habilidade.DanoDaHabilidade;
import br.com.flyrpg.regras.dnd5e.Habilidade.Onde;
import br.com.flyrpg.regras.dnd5e.Monstro;
import br.com.flyrpg.regras.dnd5e.NivelDeDesafio;
import br.com.flyrpg.regras.dnd5e.Pericia;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.TipoDeDano;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

/** Os 334 monstros do catálogo contra a fonte em inglês. */
class MonstrosTest {

    private static final Map<String, JsonNode> FONTE = SrdDeTeste.fonte("Monsters");
    private static final List<ArquivoDoSrd.Entrada> ENTRADAS = SrdDeTeste.catalogo("monstros");
    private static final Map<String, Monstro> MONSTROS = new LinkedHashMap<>();

    static {
        ENTRADAS.forEach(e -> MONSTROS.put(e.codigo(), SrdDeTeste.regra(e, Monstro.class)));
    }

    private static final Map<Onde, String> ONDE = Map.of(Onde.TRACO, "special_abilities", Onde.ACAO, "actions",
            Onde.REACAO, "reactions", Onde.LENDARIA, "legendary_actions");
    private static final Pattern DADOS_DE_VIDA = Pattern.compile("(\\d+)d(\\d+)([+-]\\d+)?");

    private static void emCadaMonstro(BiConsumer<Monstro, JsonNode> conferir) {
        ENTRADAS.forEach(e -> conferir.accept(MONSTROS.get(e.codigo()), FONTE.get(e.original())));
    }

    private interface Conferencia {
        void conferir(String onde, Habilidade habilidade, String ingles);
    }

    private static void emCadaHabilidade(Conferencia conferencia) {
        emCadaMonstro((monstro, original) -> ONDE.forEach((onde, campo) -> {
            List<Habilidade> traduzidas = monstro.habilidades().stream().filter(h -> h.onde() == onde).toList();
            for (int i = 0; i < traduzidas.size(); i++) {
                conferencia.conferir(monstro.nome() + " / " + traduzidas.get(i).nome(), traduzidas.get(i),
                        limpo(original.get(campo).get(i).get("desc").asString()));
            }
        }));
    }

    /** A fonte mistura três tipos de travessão e de menos. */
    private static String limpo(String texto) {
        return texto.replaceAll("[−–]", "-").replaceAll("\\s+", " ").strip();
    }

    // ---------- A lista ----------

    @Test
    void saoTodosOsMonstrosDaFonteSemRepetir() {
        assertThat(ENTRADAS).extracting(ArquivoDoSrd.Entrada::original).containsExactlyInAnyOrderElementsOf(FONTE.keySet())
                .hasSize(334);
        assertThat(ENTRADAS).extracting(ArquivoDoSrd.Entrada::codigo).doesNotHaveDuplicates();
        assertThat(ENTRADAS).extracting(ArquivoDoSrd.Entrada::nome).doesNotHaveDuplicates();
    }

    /** Os códigos do catálogo antigo: CA, PV e ND que os encontros salvos já usavam. */
    @Test
    void osMonstrosDosEncontrosAntigosContinuamValendo() {
        String antigos = """
                rato-gigante 12 7 1/8
                kobold 12 5 1/8
                plebeu 10 4 0
                cultista 12 9 1/8
                bandido 12 11 1/8
                guarda 16 11 1/8
                goblin 15 7 1/4
                esqueleto 13 13 1/4
                zumbi 8 22 1/4
                lobo 13 11 1/4
                gnoll 15 22 1/2
                orc 13 15 1/2
                hobgoblin 18 11 1/2
                urso-pardo 11 34 1
                aranha-gigante 14 26 1
                lobo-atroz 14 37 1
                ogro 11 59 2
                urso-coruja 13 59 3
                ghoul 12 22 1
                bugbear 16 27 1
                troll 15 84 5
                """;
        assertThat(antigos.lines()).hasSize(21).allSatisfy(linha -> {
            String[] partes = linha.split(" ");
            Monstro monstro = MONSTROS.get(partes[0]);
            assertThat(monstro).as(partes[0]).isNotNull();
            assertThat(List.of(monstro.classeDeArmadura() + "", monstro.pv() + "", monstro.nd()))
                    .containsExactly(partes[1], partes[2], partes[3]);
        });
    }

    // ---------- Os números ----------

    /**
     * Nestes a fonte dá um XP que não é o do ND na tabela do SRD (o dretch, de ND 1/4, vale 50 e não 25).
     * O FlyRPG usa sempre a tabela.
     */
    private static final Set<String> XP_TROCADO_NA_FONTE = Set.of("dretch", "cavalo-de-montaria",
            "filhote-de-dragao-de-latao", "gnomo-das-profundezas-svirfneblin", "sapo", "cavalo-marinho");

    @Test
    void osCamposSaoOsDaFonte() {
        emCadaMonstro((m, original) -> {
            String nome = m.nome();
            assertThat(m.erros()).as(nome).isEmpty();
            assertThat(m.classeDeArmadura()).as(nome).isEqualTo(original.get("armor_class").get(0).get("value").asInt());
            assertThat(m.pv()).as(nome).isEqualTo(original.get("hit_points").asInt());
            assertThat(m.dadosDeVida()).as(nome).isEqualTo(original.get("hit_points_roll").asString());
            if (!XP_TROCADO_NA_FONTE.contains(m.codigo())) {
                assertThat(m.xp()).as(nome).isEqualTo(original.get("xp").asInt());
            }
            assertThat(m.percepcaoPassiva()).as(nome).isEqualTo(original.get("senses").get("passive_perception").asInt());

            JsonNode deslocamentos = original.get("speed");
            Map<String, Integer> meus = new HashMap<>();
            meus.put("walk", m.deslocamento() == 0 ? null : (Integer) m.deslocamento());
            meus.put("fly", m.voo());
            meus.put("swim", m.natacao());
            meus.put("climb", m.escalada());
            meus.put("burrow", m.escavacao());
            meus.forEach((tipo, valor) -> assertThat(valor == null || valor == 0 ? "0 ft." : valor + " ft.").as(nome + " " + tipo)
                    .isEqualTo(deslocamentos.has(tipo) ? deslocamentos.get(tipo).asString() : "0 ft."));
            assertThat(m.paira()).as(nome).isEqualTo(deslocamentos.has("hover"));

            assertThat(Stream.of(Atributo.values()).map(m.atributos()::valor)).as(nome).containsExactlyElementsOf(
                    Stream.of("strength", "dexterity", "constitution", "intelligence", "wisdom", "charisma")
                            .map(a -> original.get(a).asInt()).toList());
        });
    }

    @Test
    void osBonusDeSalvaguardaEPericiaSaoOsDaFonte() {
        emCadaMonstro((m, original) -> {
            List<Integer> salvaguardas = new ArrayList<>();
            List<Integer> pericias = new ArrayList<>();
            original.get("proficiencies").forEach(p -> (p.get("proficiency").get("index").asString().startsWith("saving")
                    ? salvaguardas : pericias).add(p.get("value").asInt()));
            assertThat(m.salvaguardas().values()).as(m.nome()).containsExactlyInAnyOrderElementsOf(salvaguardas);
            assertThat(m.pericias().values()).as(m.nome()).containsExactlyInAnyOrderElementsOf(pericias);
        });
        assertThat(MONSTROS.get("dragao-vermelho-adulto").salvaguardas()).isEqualTo(Map.of(Atributo.DESTREZA, 6,
                Atributo.CONSTITUICAO, 13, Atributo.SABEDORIA, 7, Atributo.CARISMA, 11));
        assertThat(MONSTROS.get("goblin").pericias()).isEqualTo(Map.of(Pericia.FURTIVIDADE, 6));
    }

    @Test
    void asDefesasSaoAsDaFonte() {
        Map<Defesa.Tipo, String> campos = Map.of(Defesa.Tipo.VULNERAVEL, "damage_vulnerabilities",
                Defesa.Tipo.RESISTENTE, "damage_resistances", Defesa.Tipo.IMUNE, "damage_immunities");
        emCadaMonstro((m, original) -> {
            campos.forEach((tipo, campo) -> {
                List<Defesa> sempre = m.defesas().stream()
                        .filter(d -> d.tipo() == tipo && d.quando() == Defesa.Quando.SEMPRE).toList();
                long comCondicao = m.defesas().stream()
                        .filter(d -> d.tipo() == tipo && d.quando() != Defesa.Quando.SEMPRE).count();
                List<String> daFonte = original.get(campo).valueStream().map(JsonNode::asString).toList();
                long simples = daFonte.stream().filter(d -> !d.contains(" ")).count();
                assertThat(sempre.stream().mapToLong(d -> d.danos().size()).sum()).as(m.nome() + " " + tipo).isEqualTo(simples);
                assertThat(comCondicao).as(m.nome() + " " + tipo).isEqualTo(daFonte.size() - simples);
            });
            assertThat(m.condicoesImunes().size() + (m.imuneAExaustao() ? 1 : 0)).as(m.nome())
                    .isEqualTo(original.get("condition_immunities").valueStream() // alguns repetem "blinded"
                            .map(c -> c.get("index").asString()).distinct().count());
        });
        assertThat(MONSTROS.get("diabrete").defesas()).containsExactly(
                new Defesa(Defesa.Tipo.RESISTENTE, Set.of(TipoDeDano.FRIO), Defesa.Quando.SEMPRE),
                new Defesa(Defesa.Tipo.RESISTENTE, Set.of(TipoDeDano.CONCUSSAO, TipoDeDano.PERFURANTE, TipoDeDano.CORTANTE),
                        Defesa.Quando.SO_NAO_MAGICO_NEM_DE_PRATA),
                new Defesa(Defesa.Tipo.IMUNE, Set.of(TipoDeDano.FOGO, TipoDeDano.VENENO), Defesa.Quando.SEMPRE));
        assertThat(MONSTROS.get("esqueleto").defesas()).contains(
                new Defesa(Defesa.Tipo.VULNERAVEL, Set.of(TipoDeDano.CONCUSSAO), Defesa.Quando.SEMPRE));
        assertThat(MONSTROS.get("zumbi").condicoesImunes()).containsExactly(Condicao.ENVENENADO);
    }

    // ---------- Traços e ações ----------

    @Test
    void ninguemPerdeuNemGanhouTracoOuAcao() {
        emCadaMonstro((m, original) -> ONDE.forEach((onde, campo) ->
                assertThat(m.habilidades().stream().filter(h -> h.onde() == onde).count()).as(m.nome() + " " + onde)
                        .isEqualTo(original.has(campo) ? original.get(campo).size() : 0)));
    }

    @Test
    void oBonusDeAtaqueEACdSaoOsDaFonte() {
        int[] ataques = {0};
        emCadaHabilidade((onde, habilidade, ingles) -> {
            Matcher ataque = Pattern.compile("^(?:Melee|Ranged)[^:]*Attack: \\+(\\d+)").matcher(ingles);
            assertThat(habilidade.ataque()).as(onde).isEqualTo(ataque.find() ? Integer.valueOf(ataque.group(1)) : null);
            if (habilidade.ataque() != null) {
                ataques[0]++;
            }
            if (habilidade.salvaguarda() != null) {
                assertThat(ingles).as(onde).contains("DC " + habilidade.salvaguarda().cd());
                assertThat(habilidade.salvaguarda().aoPassar() == Habilidade.AoPassar.METADE).as(onde)
                        .isEqualTo(ingles.contains("half as much") && habilidade.danos().stream()
                                .anyMatch(d -> d.quando() == DanoDaHabilidade.Quando.SALVAGUARDA));
            } else if (!habilidade.nome().startsWith("Conjuração")) {
                assertThat(ingles).as(onde).doesNotContainPattern("DC \\d+ \\w+ saving throw");
            }
        });
        assertThat(ataques[0]).isGreaterThan(500);
    }

    /** Todo "N (dados) de dano" da fonte dá para rolar, e nada foi inventado. */
    @Test
    void osDanosSaoOsDaFonte() {
        Pattern doTexto = Pattern.compile("(\\d+d\\d+(?: ?[+-] ?\\d+)?)\\)? (?:\\w+ )?damage");
        emCadaHabilidade((onde, habilidade, ingles) -> {
            Set<String> daFonte = achar(ingles, doTexto);
            Set<String> meus = habilidade.danos().stream().map(DanoDaHabilidade::dados).filter(d -> d.contains("d"))
                    .collect(java.util.stream.Collectors.toSet());
            assertThat(meus).as(onde).isEqualTo(daFonte);
        });
        Habilidade ferrao = acao("diabrete", "Ferrão (Mordida na Forma de Fera)");
        assertThat(ferrao.danos()).containsExactly(
                new DanoDaHabilidade("1d4+3", TipoDeDano.PERFURANTE, DanoDaHabilidade.Quando.SEMPRE),
                new DanoDaHabilidade("3d6", TipoDeDano.VENENO, DanoDaHabilidade.Quando.SALVAGUARDA));
        assertThat(ferrao.salvaguarda()).isEqualTo(new Habilidade.Salvaguarda(Atributo.CONSTITUICAO, 11, Habilidade.AoPassar.METADE));
        assertThat(acao("guarda", "Lança").danos()).extracting(DanoDaHabilidade::quando)
                .containsExactly(DanoDaHabilidade.Quando.SEMPRE, DanoDaHabilidade.Quando.ALTERNATIVA);
    }

    private static Habilidade acao(String monstro, String nome) {
        return MONSTROS.get(monstro).habilidades().stream().filter(h -> h.nome().equals(nome)).findFirst().orElseThrow();
    }

    // ---------- Os textos ----------

    private static final Pattern INGLES = Pattern.compile("\\b(the|you|and|spell|target|creature|with|damage|feet|its|must)\\b",
            Pattern.CASE_INSENSITIVE);

    @Test
    void todoTextoEstaEmPortugues() {
        emCadaMonstro((m, original) -> {
            String campos = String.join(" ", m.nome(), m.tamanho(), m.tipo(), m.alinhamento(), "" + m.armadura(),
                    "" + m.sentidos(), "" + m.idiomas(), "" + m.descricao());
            assertThat(campos).as(m.nome()).doesNotContainPattern(INGLES);
            assertThat(m.descricao() != null).as(m.nome()).isEqualTo(original.has("desc"));
            assertThat(m.idiomas() != null).as(m.nome()).isEqualTo(!original.get("languages").asString().isEmpty());
        });
        emCadaHabilidade((onde, habilidade, ingles) -> {
            assertThat(habilidade.nome()).as(onde).isNotBlank();
            assertThat(habilidade.descricao()).as(onde).isNotBlank().doesNotContainPattern(INGLES)
                    .doesNotContainPattern("[@$%~{}\\[\\]¶]"); // marcas do molde que o script não trocou
            // Uma tradução muito mais curta perdeu alguma regra
            assertThat((double) habilidade.descricao().length() / ingles.length()).as(onde + ": tamanho").isGreaterThan(0.6);
        });
    }

    @Test
    void osDadosAsCdsEAsDistanciasDoTextoSaoOsDaFonte() {
        Pattern dados = Pattern.compile("(\\d+d\\d+(?: ?[+-] ?\\d+)?)");
        emCadaHabilidade((onde, habilidade, ingles) -> {
            String portugues = limpo(habilidade.descricao());
            assertThat(achar(portugues, dados)).as(onde + ": dados").isEqualTo(achar(ingles, dados));
            assertThat(achar(portugues, Pattern.compile("CD (\\d+)"))).as(onde + ": CD")
                    .isEqualTo(achar(ingles, Pattern.compile("DC (?:of )?(\\d+)")));
            for (String pes : achar(ingles, Pattern.compile("(\\d+)[- ](?:ft|feet|foot)\\b"))) {
                String metros = String.format(java.util.Locale.of("pt", "BR"), "%.1f", Integer.parseInt(pes) * 0.3).replace(",0", "");
                assertThat(portugues).as(onde + ": " + pes + " pés").contains(metros + " m");
            }
        });
    }

    private static Set<String> achar(String texto, Pattern padrao) {
        return padrao.matcher(texto).results().map(r -> r.group(1).replace(" ", "")).collect(java.util.stream.Collectors.toSet());
    }

    // ---------- As contas do 5e ----------

    @Test
    void oPvMedioBateComOsDadosDeVida() {
        for (Monstro monstro : MONSTROS.values()) {
            Matcher dados = DADOS_DE_VIDA.matcher(monstro.dadosDeVida());
            assertTrue(dados.matches(), "Fórmula inválida: " + monstro.codigo());
            int quantidade = Integer.parseInt(dados.group(1));
            int faces = Integer.parseInt(dados.group(2));
            int bonus = dados.group(3) == null ? 0 : Integer.parseInt(dados.group(3));
            assertEquals(Math.max(1, quantidade * (faces + 1) / 2 + bonus), monstro.pv(), "PV de " + monstro.nome());
        }
    }

    @Test
    void oBonusDosDadosDeVidaSegueAConstituicao() {
        for (Monstro monstro : MONSTROS.values()) {
            if (monstro.codigo().equals("fanatico-do-culto")) { // o SRD diz 22 (6d8 - 5), mesmo com CON 12
                continue;
            }
            Matcher dados = DADOS_DE_VIDA.matcher(monstro.dadosDeVida());
            dados.matches();
            int quantidade = Integer.parseInt(dados.group(1));
            int bonus = dados.group(3) == null ? 0 : Integer.parseInt(dados.group(3));
            int modDeCon = Math.floorDiv(monstro.atributos().constituicao() - 10, 2);
            assertEquals(quantidade * modDeCon, bonus, "Bônus de PV de " + monstro.nome());
        }
    }

    @Test
    void oXpVemDaTabelaDoNivelDeDesafio() {
        assertEquals(50, MONSTROS.get("goblin").xp());
        assertEquals(1_800, MONSTROS.get("troll").xp());
        assertEquals(10, NivelDeDesafio.xp("0"));
        assertEquals(155_000, NivelDeDesafio.xp("30"));
    }

    @Test
    void ndDesconhecidoNaoVale() {
        assertFalse(NivelDeDesafio.valido("1/3"));
        assertThrows(IllegalArgumentException.class, () -> NivelDeDesafio.xp("31"));
        assertThrows(RegraVioladaException.class, () -> SrdDeTeste.regra(
                new ArquivoDoSrd.Entrada("x", "X", null, Map.of("nd", "99"), List.of()), Monstro.class));
    }
}
