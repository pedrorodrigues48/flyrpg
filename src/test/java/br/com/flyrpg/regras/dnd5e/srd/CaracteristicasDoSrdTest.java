package br.com.flyrpg.regras.dnd5e.srd;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.SrdDeTeste;
import br.com.flyrpg.conteudo.ArquivoDoSrd;
import br.com.flyrpg.regras.dnd5e.Atributos;
import br.com.flyrpg.regras.dnd5e.Caracteristica;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.Contador;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.Estado;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.Origem;
import br.com.flyrpg.regras.dnd5e.Classe;
import br.com.flyrpg.regras.dnd5e.GuiaDaClasse;
import br.com.flyrpg.regras.dnd5e.Subclasse;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

/** As características geradas, conferidas com as tabelas da fonte em inglês. */
class CaracteristicasDoSrdTest {

    private static final Map<String, String> EM_INGLES = Map.ofEntries(
            Map.entry("barbaro", "barbarian"), Map.entry("bardo", "bard"), Map.entry("bruxo", "warlock"),
            Map.entry("clerigo", "cleric"), Map.entry("druida", "druid"), Map.entry("feiticeiro", "sorcerer"),
            Map.entry("guerreiro", "fighter"), Map.entry("ladino", "rogue"), Map.entry("mago", "wizard"),
            Map.entry("monge", "monk"), Map.entry("paladino", "paladin"), Map.entry("patrulheiro", "ranger"));
    private static final Map<String, JsonNode> NIVEIS = SrdDeTeste.fonte("Levels");
    private static final Map<String, GuiaDaClasse> GUIAS = SrdDeTeste.guias();
    private static final List<Subclasse> SUBCLASSES = SrdDeTeste.catalogo("subclasses").stream()
            .map(e -> SrdDeTeste.regra(e, Subclasse.class)).toList();

    private static JsonNode fonte(String classe, int nivel) {
        return NIVEIS.get(EM_INGLES.get(classe) + "-" + nivel).get("class_specific");
    }

    private static Caracteristica da(String classe, String codigo) {
        return GUIAS.get(classe).caracteristicas().stream().filter(c -> c.codigo().equals(codigo)).findFirst().orElseThrow();
    }

    private static int usos(String classe, String codigo, int nivel) {
        Origem origem = new Origem(classe, classe, classe, nivel, true, GUIAS.get(classe).caracteristicas());
        return new CaracteristicasDoPersonagem(List.of(origem), Estado.NOVO, true)
                .contadores(new Atributos(10, 10, 10, 10, 10, 16)).stream()
                .filter(c -> c.chave().equals(classe + "/" + codigo)).map(Contador::total).findFirst().orElse(0);
    }

    private static Stream<Caracteristica> todas() {
        return Stream.concat(GUIAS.values().stream().flatMap(g -> g.caracteristicas().stream()),
                SUBCLASSES.stream().flatMap(s -> s.caracteristicas().stream()));
    }

    @Test
    void cadaClasseTemOGuiaEUmaSubclasse() {
        assertThat(GUIAS.keySet()).containsExactlyInAnyOrderElementsOf(Classes.todas().stream().map(Classe::codigo).toList());
        assertThat(SUBCLASSES).extracting(Subclasse::classe).containsExactlyInAnyOrderElementsOf(GUIAS.keySet());
    }

    @Test
    void oNivelDaSubclasseEhODaTabela() {
        SUBCLASSES.forEach(s -> assertThat(s.caracteristicas()).as(s.nome())
                .allMatch(c -> c.nivel() >= GUIAS.get(s.classe()).subclasseNoNivel()));
        GUIAS.values().forEach(g -> assertThat(Progressoes.porCodigo(g.codigo()).orElseThrow()
                .ganhosNo(g.subclasseNoNivel())).as(g.codigo()).contains(g.nomeDaSubclasse()));
    }

    @Test
    void nadaTemErroNemCodigoRepetido() {
        SUBCLASSES.forEach(s -> assertThat(s.erros()).as(s.nome()).isEmpty());
        GUIAS.values().forEach(g -> {
            assertThat(g.caracteristicas()).allSatisfy(c -> assertThat(c.erros()).isEmpty());
            assertThat(g.caracteristicas()).extracting(Caracteristica::codigo).doesNotHaveDuplicates();
        });
    }

    @Test
    void todoTextoEstaEscritoEEmPortugues() {
        Pattern ingles = Pattern.compile("\\b(the|you|your|and|with|when|spell|hit points|saving throw)\\b", Pattern.CASE_INSENSITIVE);
        todas().forEach(c -> assertThat(c.descricao()).as(c.nome()).isNotBlank()
                .doesNotContainPattern(ingles).doesNotContain("[", "{"));
        todas().filter(c -> c.escolha() != null).flatMap(c -> c.escolha().opcoes().stream())
                .forEach(o -> assertThat(o.nome()).isNotBlank());
    }

    @Test
    void asMagiasQueElasCitamExistem() {
        List<String> citadas = new ArrayList<>();
        SUBCLASSES.forEach(s -> s.magias().values().forEach(citadas::addAll));
        todas().filter(c -> c.escolha() != null).flatMap(c -> c.escolha().opcoes().stream()).forEach(o -> {
            citadas.addAll(o.aVontade());
            o.magias().values().forEach(citadas::addAll);
        });
        assertThat(citadas).isNotEmpty().allMatch(m -> SrdDeTeste.magia(m).isPresent());
    }

    @Test
    void osContadoresSeguemAsTabelasDaFonteEmTodosOsNiveis() {
        for (int nivel = 1; nivel <= 20; nivel++) {
            int furias = fonte("barbaro", nivel).get("rage_count").asInt();
            assertThat(usos("barbaro", "furia", nivel)).isEqualTo(furias == 9999 ? -1 : furias);
            assertThat(usos("clerigo", "canalizar-divindade", nivel))
                    .isEqualTo(fonte("clerigo", nivel).get("channel_divinity_charges").asInt());
            assertThat(usos("guerreiro", "surto-de-acao", nivel)).isEqualTo(fonte("guerreiro", nivel).get("action_surges").asInt());
            assertThat(usos("guerreiro", "indomavel", nivel)).isEqualTo(fonte("guerreiro", nivel).get("indomitable_uses").asInt());
            assertThat(usos("monge", "ki", nivel)).isEqualTo(fonte("monge", nivel).get("ki_points").asInt());
            assertThat(usos("feiticeiro", "fonte-de-magia", nivel))
                    .isEqualTo(fonte("feiticeiro", nivel).get("sorcery_points").asInt());
        }
    }

    @Test
    void asEscolhasEOsDadosSeguemAsTabelasDaFonteEmTodosOsNiveis() {
        for (int nivel = 1; nivel <= 20; nivel++) {
            int n = nivel;
            assertThat(da("feiticeiro", "metamagia").escolha().quantasNo(n))
                    // A tabela da fonte adianta a quarta para o 16º nível; o texto da característica (metamagic-3) diz 17º
                    .isEqualTo(n == 16 ? 3 : fonte("feiticeiro", n).get("metamagic_known").asInt());
            assertThat(da("bruxo", "invocacoes-misticas").escolha().quantasNo(n))
                    // A fonte adianta a terceira e a quarta em um nível; a tabela do SRD 5.1 dá no 5º e no 7º
                    .isEqualTo(n == 4 ? 2 : n == 6 ? 3 : fonte("bruxo", n).get("invocations_known").asInt());
            assertThat(da("patrulheiro", "inimigo-favorito").escolha().quantasNo(n))
                    .isEqualTo(fonte("patrulheiro", n).get("favored_enemies").asInt());
            assertThat(da("patrulheiro", "explorador-natural").escolha().quantasNo(n))
                    .isEqualTo(fonte("patrulheiro", n).get("favored_terrain").asInt());
            int arcanos = Stream.of(6, 7, 8, 9).mapToInt(c -> fonte("bruxo", n).get("mystic_arcanum_level_" + c).asInt()).sum();
            assertThat(da("bruxo", "arcano-mistico").escolha().quantasNo(n)).isEqualTo(arcanos);

            JsonNode furtivo = fonte("ladino", n).get("sneak_attack");
            assertThat(da("ladino", "ataque-furtivo").danoExtra().dados().entrySet().stream().filter(e -> e.getKey() <= n)
                    .max(Map.Entry.comparingByKey()).orElseThrow().getValue())
                    .isEqualTo(furtivo.get("dice_count").asInt() + "d" + furtivo.get("dice_value").asInt());
        }
    }

    @Test
    void osEfeitosPorNivelSeguemAsTabelasDaFonte() {
        for (int nivel = 1; nivel <= 20; nivel++) {
            assertThat(valor("barbaro", "furia", nivel)).isEqualTo(fonte("barbaro", nivel).get("rage_damage_bonus").asInt());
            assertThat(valor("monge", "movimento-sem-armadura", nivel))
                    .isEqualTo(fonte("monge", nivel).get("unarmored_movement").asInt());
        }
    }

    private static int valor(String classe, String codigo, int nivel) {
        return da(classe, codigo).efeitos().stream().filter(f -> f.nivel() <= nivel)
                .max(java.util.Comparator.comparingInt(Caracteristica.Faixa::nivel))
                .map(f -> f.efeitos().getFirst().valor()).orElse(0);
    }

    /** O gerador para se uma característica da fonte ficar sem tradução; aqui, o que saiu bate com ela. */
    @Test
    void cadaCaracteristicaChegaNoNivelDaFonte() {
        Map<String, JsonNode> fonte = SrdDeTeste.fonte("Features");
        List<Map<?, ?>> geradas = Stream.of("classes", "subclasses").flatMap(a -> SrdDeTeste.catalogo(a).stream())
                .map(ArquivoDoSrd.Entrada::dados).flatMap(d -> ((List<?>) d.get("caracteristicas")).stream())
                .<Map<?, ?>>map(c -> (Map<?, ?>) c).filter(c -> c.get("original") != null && !c.get("original").equals("")).toList();
        assertThat(geradas).hasSizeGreaterThan(130).allSatisfy(c ->
                assertThat(c.get("nivel")).as((String) c.get("original"))
                        .isEqualTo(fonte.get((String) c.get("original")).get("level").asInt()));
    }
}
