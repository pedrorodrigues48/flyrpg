package br.com.flyrpg.regras.dnd5e.srd;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.SrdDeTeste;
import br.com.flyrpg.conteudo.ArquivoDoSrd;
import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.Conjuracao;
import br.com.flyrpg.regras.dnd5e.EscolaDeMagia;
import br.com.flyrpg.regras.dnd5e.Magia;
import br.com.flyrpg.regras.dnd5e.RolagemDaMagia;
import br.com.flyrpg.regras.dnd5e.RolagemDaMagia.OQue;
import br.com.flyrpg.regras.dnd5e.TipoDeDano;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

/** As 319 magias do catálogo contra a fonte em inglês. */
class MagiasTest {

    private static final Map<String, JsonNode> FONTE = SrdDeTeste.fonte("Spells");
    private static final List<ArquivoDoSrd.Entrada> MAGIAS = SrdDeTeste.catalogo("magias");

    private static Magia magia(String codigo) {
        return SrdDeTeste.magia(codigo).orElseThrow(() -> new AssertionError("Falta " + codigo));
    }

    private static Magia regra(ArquivoDoSrd.Entrada entrada) {
        return magia(entrada.codigo());
    }

    @Test
    void saoTodasAsMagiasDaFonteSemRepetir() {
        assertThat(MAGIAS).extracting(ArquivoDoSrd.Entrada::original).containsExactlyInAnyOrderElementsOf(FONTE.keySet())
                .hasSize(319);
        assertThat(MAGIAS).extracting(ArquivoDoSrd.Entrada::codigo).doesNotHaveDuplicates();
        assertThat(MAGIAS).extracting(ArquivoDoSrd.Entrada::nome).doesNotHaveDuplicates();
    }

    /** Os códigos do catálogo antigo, com o círculo e as classes que já valiam. */
    @Test
    void asMagiasQueOsPersonagensJaUsamContinuamValendo() {
        String antigas = """
                chama-sagrada 0 clerigo
                ilusao-menor 0 bardo bruxo feiticeiro mago
                luz 0 bardo clerigo feiticeiro mago
                maos-magicas 0 bardo bruxo feiticeiro mago
                mensagem 0 bardo feiticeiro mago
                orientacao 0 clerigo druida
                poupar-os-moribundos 0 clerigo
                prestidigitacao 0 bardo bruxo feiticeiro mago
                raio-de-fogo 0 feiticeiro mago
                raio-de-gelo 0 feiticeiro mago
                rajada-mistica 0 bruxo
                resistencia 0 clerigo druida
                shillelagh 0 druida
                taumaturgia 0 clerigo
                zombaria-viciosa 0 bardo
                armadura-arcana 1 feiticeiro mago
                bencao 1 clerigo paladino
                compreender-idiomas 1 bardo bruxo feiticeiro mago
                curar-ferimentos 1 bardo clerigo druida paladino patrulheiro
                detectar-magia 1 bardo clerigo druida paladino patrulheiro feiticeiro mago
                enfeiticar-pessoa 1 bardo bruxo druida feiticeiro mago
                escudo-arcano 1 feiticeiro mago
                escudo-da-fe 1 clerigo paladino
                fogo-das-fadas 1 bardo druida
                identificar 1 bardo mago
                maos-flamejantes 1 feiticeiro mago
                misseis-magicos 1 feiticeiro mago
                onda-trovejante 1 bardo druida feiticeiro mago
                palavra-curativa 1 bardo clerigo druida
                protecao-contra-o-bem-e-o-mal 1 bruxo clerigo paladino mago
                recuo-acelerado 1 bruxo feiticeiro mago
                sono 1 bardo feiticeiro mago
                arma-espiritual 2 clerigo
                imobilizar-pessoa 2 bardo bruxo clerigo druida feiticeiro mago
                invisibilidade 2 bardo bruxo feiticeiro mago
                passo-nebuloso 2 bruxo feiticeiro mago
                raio-ardente 2 feiticeiro mago
                restauracao-menor 2 bardo clerigo druida paladino patrulheiro
                bola-de-fogo 3 feiticeiro mago
                contramagica 3 bruxo feiticeiro mago
                dissipar-magia 3 bardo bruxo clerigo druida paladino feiticeiro mago
                espiritos-guardioes 3 clerigo
                relampago 3 feiticeiro mago
                revivificar 3 clerigo paladino
                velocidade 3 feiticeiro mago
                voo 3 bruxo feiticeiro mago
                """;
        assertThat(antigas.lines()).hasSize(46).allSatisfy(linha -> {
            String[] partes = linha.split(" ");
            Magia magia = magia(partes[0]);
            assertThat(magia.circulo()).isEqualTo(Integer.parseInt(partes[1]));
            assertThat(magia.classes()).contains(List.of(partes).subList(2, partes.length).toArray(String[]::new));
        });
    }

    @Test
    void cadaConjuradorTemOpcoesSuficientesProComeco() {
        Set<String> conjuradores = Conjuracoes.todas().stream().map(Conjuracao::codigoDaClasse).collect(Collectors.toSet());
        for (ArquivoDoSrd.Entrada entrada : MAGIAS) {
            assertThat(regra(entrada).classes()).as(entrada.nome()).isNotEmpty().isSubsetOf(conjuradores);
        }
        for (Conjuracao conjuracao : Conjuracoes.todas()) {
            String classe = conjuracao.codigoDaClasse();
            List<Magia> daClasse = MAGIAS.stream().map(MagiasTest::regra).filter(m -> m.daClasse(classe)).toList();
            assertThat(daClasse.stream().filter(Magia::truque).count()).as(classe)
                    .isGreaterThanOrEqualTo(conjuracao.truquesNo(1));
            assertThat(daClasse.stream().filter(m -> m.circulo() == 1).count()).as(classe).isGreaterThanOrEqualTo(2);
        }
    }

    // ---------- Os números ----------

    @Test
    void osCamposSaoOsDaFonte() {
        for (ArquivoDoSrd.Entrada entrada : MAGIAS) {
            JsonNode original = FONTE.get(entrada.original());
            Magia magia = regra(entrada);

            assertThat(magia.erros()).as(entrada.nome()).isEmpty();
            assertThat(magia.circulo()).as(entrada.nome()).isEqualTo(original.get("level").asInt());
            assertThat(magia.concentracao()).as(entrada.nome()).isEqualTo(original.get("concentration").asBoolean());
            assertThat(magia.ritual()).as(entrada.nome()).isEqualTo(original.get("ritual").asBoolean());
            assertThat(magia.classes().size()).as(entrada.nome()).isGreaterThanOrEqualTo(original.get("classes").size());
            assertThat(magia.componentes()).as(entrada.nome()).isEqualTo(
                    original.get("components").valueStream().map(JsonNode::asString).collect(Collectors.joining(", ")));
            assertThat(magia.material() != null).as(entrada.nome()).isEqualTo(original.has("material"));
            assertThat(magia.emCirculosMaiores() != null).as(entrada.nome()).isEqualTo(original.has("higher_level"));
            if (original.has("attack_type")) {
                assertThat(magia.ataque()).as(entrada.nome()).isEqualTo(original.get("attack_type").asString().equals("melee")
                        ? Magia.Ataque.CORPO_A_CORPO : Magia.Ataque.A_DISTANCIA);
            }
        }
    }

    /** Cada linha das tabelas "damage_at_slot_level", "heal_at_slot_level" e "damage_at_character_level". */
    @Test
    void oDanoEACuraDeCadaCirculoSaoOsDaFonte() {
        int conferidos = 0;
        for (ArquivoDoSrd.Entrada entrada : MAGIAS) {
            if (entrada.original().equals("flame-strike")) { // "4d6 OR 5d6": tem teste próprio
                continue;
            }
            JsonNode original = FONTE.get(entrada.original());
            Magia magia = regra(entrada);
            JsonNode dano = original.path("damage");
            List<JsonNode> danos = dano.isArray() ? dano.valueStream().toList() : dano.isMissingNode() ? List.of() : List.of(dano);
            Stream<JsonNode> tabelas = Stream.concat(
                    danos.stream().map(d -> d.has("damage_at_slot_level") ? d.get("damage_at_slot_level")
                            : d.get("damage_at_character_level")),
                    original.has("heal_at_slot_level") ? Stream.of(original.get("heal_at_slot_level")) : Stream.empty());
            int qual = 0;
            for (JsonNode tabela : tabelas.toList()) {
                RolagemDaMagia rolagem = magia.rolagens().get(qual++);
                for (Map.Entry<String, JsonNode> linha : tabela.properties()) {
                    int nivel = Integer.parseInt(linha.getKey());
                    String esperado = linha.getValue().asString().replace(" ", "");
                    assertThat(rolagem.somaAtributo()).as(entrada.nome()).isEqualTo(esperado.contains("MOD"));
                    assertThat(rolagem.expressao(magia.passos(nivel, nivel), 0)).as(entrada.nome() + " " + nivel)
                            .isEqualTo(esperado.replace("+MOD", ""));
                    conferidos++;
                }
            }
        }
        assertThat(conferidos).isGreaterThan(250);
    }

    /** O que não está nos campos veio do texto: todo dado do catálogo tem que aparecer na fonte. */
    @Test
    void todoDadoDoCatalogoApareceNaFonte() {
        for (ArquivoDoSrd.Entrada entrada : MAGIAS) {
            Set<String> daFonte = dados(textoCru(FONTE.get(entrada.original())) + FONTE.get(entrada.original()));
            for (RolagemDaMagia rolagem : regra(entrada).rolagens()) {
                assertThat(daFonte).as(entrada.nome()).containsAll(dados(rolagem.dados()));
                if (rolagem.aMais() != null) {
                    assertThat(daFonte).as(entrada.nome()).containsAll(dados(rolagem.aMais()));
                }
            }
        }
    }

    @Test
    void aSalvaguardaEADaFonte() {
        Map<String, Atributo> atributos = Map.of("str", Atributo.FORCA, "dex", Atributo.DESTREZA, "con", Atributo.CONSTITUICAO,
                "int", Atributo.INTELIGENCIA, "wis", Atributo.SABEDORIA, "cha", Atributo.CARISMA);
        Map<String, Magia.AoPassar> aoPassar = Map.of("half", Magia.AoPassar.METADE, "none", Magia.AoPassar.NADA,
                "other", Magia.AoPassar.OUTRO);
        for (ArquivoDoSrd.Entrada entrada : MAGIAS) {
            JsonNode dc = FONTE.get(entrada.original()).path("dc");
            Magia.Salvaguarda salvaguarda = regra(entrada).salvaguarda();
            if (entrada.original().equals("contact-other-plane")) {
                assertThat(salvaguarda).isNull(); // quem conjura é que resiste, contra CD 15
            } else if (!dc.isMissingNode()) {
                assertThat(salvaguarda).as(entrada.nome()).isEqualTo(new Magia.Salvaguarda(
                        atributos.get(dc.at("/dc_type/index").asString()), aoPassar.get(dc.get("dc_success").asString())));
            } else if (salvaguarda != null) {
                assertThat(textoCru(FONTE.get(entrada.original())).toLowerCase()).as(entrada.nome()).contains("saving throw");
            }
        }
    }

    @Test
    void magiasConhecidasComoNoSrd() {
        Magia bola = magia("bola-de-fogo");
        assertThat(bola.escola()).isEqualTo(EscolaDeMagia.EVOCACAO);
        assertThat(bola.concentracao()).isFalse();
        assertThat(bola.classes()).containsExactlyInAnyOrder("feiticeiro", "mago");
        assertThat(bola.alcance()).isEqualTo("45 m");
        assertThat(bola.salvaguarda()).isEqualTo(new Magia.Salvaguarda(Atributo.DESTREZA, Magia.AoPassar.METADE));
        assertThat(bola.area()).isEqualTo(new Magia.Area(Magia.Forma.ESFERA, 20));
        assertThat(bola.rolagens()).containsExactly(new RolagemDaMagia(OQue.DANO, "8d6", "1d6", 1, false, TipoDeDano.FOGO));

        Magia rajada = magia("rajada-mistica");
        assertThat(List.of(1, 5, 11, 17)).extracting(nivel -> rajada.vezes(rajada.passos(0, nivel))).containsExactly(1, 2, 3, 4);
        Magia ardente = magia("raio-ardente");
        assertThat(ardente.vezes(ardente.passos(4, 7))).isEqualTo(5);

        assertThat(magia("detectar-magia").concentracao()).isTrue();
        assertThat(magia("detectar-magia").ritual()).isTrue();
        assertThat(magia("detectar-magia").duracao()).isEqualTo("Concentração, até 10 minutos");
    }

    /** Coluna de Chamas: só um dos dois danos cresce com o círculo. */
    @Test
    void colunaDeChamasCresceEmUmDosDanos() {
        Magia coluna = magia("coluna-de-chamas");

        assertThat(coluna.rolagens()).extracting(r -> r.expressao(coluna.passos(7, 13), 0)).containsExactly("6d6", "4d6");
    }

    // ---------- A tradução ----------

    private static final Pattern INGLES = Pattern.compile("\\b(the|you|and|spell|target|creature|with|damage|feet)\\b",
            Pattern.CASE_INSENSITIVE);

    @Test
    void todaDescricaoEstaEmPortugues() {
        for (ArquivoDoSrd.Entrada entrada : MAGIAS) {
            Magia magia = regra(entrada);
            String texto = texto(magia);

            assertThat(magia.descricao()).as(entrada.nome()).isNotBlank();
            assertThat(texto).as(entrada.nome()).doesNotContainPattern(INGLES);
            // Uma tradução muito mais curta perdeu alguma regra
            double proporcao = (double) texto.length() / textoCru(FONTE.get(entrada.original())).length();
            assertThat(proporcao).as(entrada.nome() + ": tamanho da tradução").isGreaterThan(0.75);
        }
    }

    @Test
    void aTraducaoTemOsMesmosDadosECdDaFonte() {
        for (ArquivoDoSrd.Entrada entrada : MAGIAS) {
            String ingles = textoCru(FONTE.get(entrada.original()));
            String portugues = texto(regra(entrada));

            assertThat(dados(portugues)).as(entrada.nome() + ": dados").isEqualTo(dados(ingles));
            assertThat(achar(portugues, "CD (\\d+)")).as(entrada.nome() + ": CD").isEqualTo(achar(ingles, "DC (\\d+)"));
            if (!entrada.original().equals("magic-mouth")) { // a fonte escreveu "10 inches" no lugar de 10 PO
                assertThat(achar(portugues.replace(".", ""), "(\\d+) PO")).as(entrada.nome() + ": PO")
                        .isEqualTo(achar(ingles.replace(",", ""), "(\\d+) ?gp"));
            }
        }
    }

    private static String texto(Magia magia) {
        return Stream.of(magia.descricao(), magia.emCirculosMaiores(), magia.material())
                .filter(t -> t != null).collect(Collectors.joining("\n"));
    }

    private static String textoCru(JsonNode original) {
        return Stream.of(original.path("desc"), original.path("higher_level")).flatMap(JsonNode::valueStream)
                .map(JsonNode::asString).collect(Collectors.joining("\n")) + "\n" + original.path("material").asString("");
    }

    /** "d8" e "1d8" são o mesmo dado; "1dl0" e "10d 10" são erros de digitação da fonte. */
    private static Set<String> dados(String texto) {
        return Pattern.compile("\\b(\\d*)d ?(\\d+)\\b").matcher(texto.replace("1dl0", "1d10")).results()
                .map(d -> (d.group(1).isEmpty() ? "1" : d.group(1)) + "d" + d.group(2)).collect(Collectors.toSet());
    }

    private static Set<String> achar(String texto, String padrao) {
        return Pattern.compile(padrao).matcher(texto).results().map((MatchResult m) -> m.group(1)).collect(Collectors.toSet());
    }
}
