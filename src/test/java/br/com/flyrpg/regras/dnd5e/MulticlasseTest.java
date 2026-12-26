package br.com.flyrpg.regras.dnd5e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.SrdDeTeste;
import br.com.flyrpg.dados.FonteFixa;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import br.com.flyrpg.regras.dnd5e.srd.Ferramentas;
import br.com.flyrpg.regras.dnd5e.srd.Idiomas;
import br.com.flyrpg.regras.dnd5e.srd.Multiclasses;
import br.com.flyrpg.regras.dnd5e.srd.Racas;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;

class MulticlasseTest {

    private static final Map<String, String> EM_INGLES = Map.ofEntries(Map.entry("barbaro", "barbarian"),
            Map.entry("bardo", "bard"), Map.entry("bruxo", "warlock"), Map.entry("clerigo", "cleric"),
            Map.entry("druida", "druid"), Map.entry("feiticeiro", "sorcerer"), Map.entry("guerreiro", "fighter"),
            Map.entry("ladino", "rogue"), Map.entry("mago", "wizard"), Map.entry("monge", "monk"),
            Map.entry("paladino", "paladin"), Map.entry("patrulheiro", "ranger"));
    private static final Map<String, Atributo> ATRIBUTOS = Map.of("str", Atributo.FORCA, "dex", Atributo.DESTREZA,
            "con", Atributo.CONSTITUICAO, "int", Atributo.INTELIGENCIA, "wis", Atributo.SABEDORIA, "cha", Atributo.CARISMA);

    private static NivelDeClasse em(Classe classe, int nivel) {
        return new NivelDeClasse(classe, nivel);
    }

    private static DadosDaFicha com(Atributos atributos, NivelDeClasse... classes) {
        return new DadosDaFicha(Racas.HUMANO, List.of(classes), atributos, Set.of(Pericia.ATLETISMO), Set.of(),
                classes[0].classe().salvaguardas(), 10, null, false, List.of());
    }

    private static final Atributos BONS = new Atributos(14, 14, 14, 14, 14, 14);
    private final SubidaDeNivel subida = new SubidaDeNivel(new FonteFixa());

    // ---------- Contra a fonte ----------

    @Test
    void osRequisitosEAsProficienciasSaoOsDaFonte() {
        Map<String, JsonNode> fonte = SrdDeTeste.fonte("Classes");
        for (Classe classe : Classes.todas()) {
            Multiclasse nossa = Multiclasses.da(classe);
            JsonNode dela = fonte.get(EM_INGLES.get(classe.codigo())).get("multi_classing");
            List<Atributo> pedidos = new ArrayList<>();
            if (nossa.bastaUm()) {
                dela.get("prerequisite_options").get("from").get("options").forEach(o -> {
                    pedidos.add(ATRIBUTOS.get(o.get("ability_score").get("index").asString()));
                    assertThat(o.get("minimum_score").asInt()).isEqualTo(Multiclasse.MINIMO);
                });
            } else {
                dela.get("prerequisites").forEach(p -> {
                    pedidos.add(ATRIBUTOS.get(p.get("ability_score").get("index").asString()));
                    assertThat(p.get("minimum_score").asInt()).isEqualTo(Multiclasse.MINIMO);
                });
            }
            assertThat(nossa.requisitos()).as(classe.nome()).containsExactlyInAnyOrderElementsOf(pedidos);

            List<String> ganha = new ArrayList<>();
            dela.get("proficiencies").forEach(p -> ganha.add(p.get("index").asString()));
            assertThat(nossa.treino().categorias().contains(CategoriaDeArma.SIMPLES)).as(classe.nome()).isEqualTo(ganha.contains("simple-weapons"));
            assertThat(nossa.treino().categorias().contains(CategoriaDeArma.MARCIAL)).as(classe.nome()).isEqualTo(ganha.contains("martial-weapons"));
            assertThat(Ferramentas.deMulticlasse(classe.codigo()).ferramentas().contains("ferramentas-de-ladrao"))
                    .as(classe.nome()).isEqualTo(ganha.contains("thieves-tools"));
            // A primeira escolha da fonte é a perícia; a segunda, só do bardo, o instrumento
            JsonNode escolhas = dela.get("proficiency_choices");
            assertThat(nossa.periciasAEscolher()).as(classe.nome()).isEqualTo(escolhas == null ? 0 : 1);
        }
    }

    @Test
    void osIdiomasEAsFerramentasSaoOsDaFonte() {
        assertThat(Idiomas.todos()).hasSameSizeAs(SrdDeTeste.fonte("Languages").keySet());
        Map<String, String> itens = new java.util.HashMap<>();
        SrdDeTeste.catalogo("equipamentos").forEach(e -> itens.put(e.codigo(), e.nome()));
        assertThat(Ferramentas.todas()).hasSize(35)
                .allSatisfy(f -> assertThat(itens).containsEntry(f.codigo(), f.nome()));
        Racas.todas().forEach(r -> assertThat(Idiomas.todos().keySet()).containsAll(r.saberes().idiomas()));
    }

    // ---------- Entrar em outra classe ----------

    @Test
    void entrarPedeOsAtributosDaClasseDeAntesEDaNova() {
        Atributos fraco = new Atributos(12, 12, 14, 12, 10, 10);

        assertThat(SubidaDeNivel.motivoParaNaoEntrar(com(fraco, em(Classes.GUERREIRO, 1)), Classes.MAGO))
                .containsExactly("Sair de Guerreiro pede FOR 13 ou DES 13", "Mago pede INT 13");
        assertThat(SubidaDeNivel.motivoParaNaoEntrar(com(BONS, em(Classes.GUERREIRO, 1)), Classes.MONGE)).isEmpty();
    }

    @Test
    void oPrimeiroNivelDaClasseNovaDaAMediaENaoODadoCheio() {
        ResultadoDaSubida resultado = subida.subir(com(BONS, em(Classes.GUERREIRO, 1)),
                PedidoDeSubida.pelaMedia().em(Classes.MAGO));

        assertThat(resultado.pvDoDado()).isEqualTo(4);
        assertThat(resultado.nivel()).isEqualTo(2);
        assertThat(resultado.dados().nivelEm("guerreiro")).isEqualTo(1);
        assertThat(resultado.dados().nivelEm("mago")).isEqualTo(1);
        // As salvaguardas são só as da primeira classe
        assertThat(resultado.dados().salvaguardas()).isEqualTo(Classes.GUERREIRO.salvaguardas());
    }

    @Test
    void oLadinoNovoEscolheUmaPericiaQueAindaNaoTem() {
        DadosDaFicha guerreiro = com(BONS, em(Classes.GUERREIRO, 1));

        assertThatThrownBy(() -> subida.subir(guerreiro, PedidoDeSubida.pelaMedia().em(Classes.LADINO)))
                .hasMessageContaining("Escolha 1 perícia de Ladino");
        assertThatThrownBy(() -> subida.subir(guerreiro, PedidoDeSubida.pelaMedia().em(Classes.LADINO, Pericia.ATLETISMO)))
                .hasMessageContaining("Você já tem proficiência em Atletismo");
        assertThat(subida.subir(guerreiro, PedidoDeSubida.pelaMedia().em(Classes.LADINO, Pericia.FURTIVIDADE))
                .dados().pericias()).contains(Pericia.FURTIVIDADE, Pericia.ATLETISMO);
    }

    @Test
    void oAumentoVemDoNivelNaClasseENaoDoTotal() {
        // Guerreiro 3 / Mago 1 está no nível 4, mas nenhuma das duas chegou ao 4º
        DadosDaFicha dados = com(BONS, em(Classes.GUERREIRO, 3), em(Classes.MAGO, 1));

        assertThat(subida.subir(dados, PedidoDeSubida.pelaMedia().em(Classes.MAGO)).dados().nivelEm("mago")).isEqualTo(2);
        assertThatThrownBy(() -> subida.subir(dados, PedidoDeSubida.pelaMedia().em(Classes.GUERREIRO)))
                .hasMessageContaining("No nível 4 a classe dá Aumento");
    }

    // ---------- Talento ----------

    private static Talento talento(Map<Atributo, Integer> minimos, boolean conjura) {
        return new Talento("teste", "Teste", "", minimos, conjura, null, false, null);
    }

    @Test
    void oTalentoEntraNoLugarDoAumento() {
        DadosDaFicha nivel3 = com(BONS, em(Classes.GUERREIRO, 3));
        PedidoDeSubida pedido = PedidoDeSubida.pelaMedia().com(talento(Map.of(Atributo.FORCA, 13), false));

        assertThat(subida.subir(nivel3, pedido).dados().atributos()).isEqualTo(BONS);
        assertThatThrownBy(() -> subida.subir(nivel3, pedido.com(AumentoDeAtributo.doisEm(Atributo.FORCA))))
                .hasMessageContaining("não os dois");
        assertThatThrownBy(() -> subida.subir(com(BONS, em(Classes.GUERREIRO, 1)), pedido))
                .hasMessageContaining("não dá aumento");
    }

    @Test
    void oTalentoConfereOsPreRequisitos() {
        DadosDaFicha nivel3 = com(BONS, em(Classes.GUERREIRO, 3));

        assertThatThrownBy(() -> subida.subir(nivel3, PedidoDeSubida.pelaMedia().com(talento(Map.of(Atributo.FORCA, 15), false))))
                .hasMessageContaining("Teste pede FOR 15");
        assertThatThrownBy(() -> subida.subir(nivel3, PedidoDeSubida.pelaMedia().com(talento(Map.of(), true))))
                .hasMessageContaining("conjurar uma magia");
        assertThat(subida.subir(com(BONS, em(Classes.MAGO, 3)), PedidoDeSubida.pelaMedia().com(talento(Map.of(), true)))
                .nivel()).isEqualTo(4);
    }

    // ---------- Espaços de magia ----------

    @Test
    void comUmaClasseQueConjuraValeATabelaDela() {
        // Paladino 5 sozinho: 4 de 1º e 2 de 2º
        assertThat(Multiclasse.espacos(List.of(em(Classes.PALADINO, 5), em(Classes.GUERREIRO, 5))).espacos().maximo())
                .isEqualTo(Map.of(1, 4, 2, 2));
    }

    @Test
    void comDuasSomaAsCompletasComMetadeDasOutras() {
        // Mago 3 + Paladino 5 (metade, para baixo: 2) = conjurador de nível 5
        assertThat(Multiclasse.espacos(List.of(em(Classes.MAGO, 3), em(Classes.PALADINO, 5))).espacos().maximo())
                .isEqualTo(Map.of(1, 4, 2, 3, 3, 2));
    }

    @Test
    void osEspacosDePactoFicamAParte() {
        Multiclasse.EspacosJuntos juntos = Multiclasse.espacos(List.of(em(Classes.BRUXO, 3), em(Classes.MAGO, 1)));

        assertThat(juntos.espacos().maximo()).isEqualTo(Map.of(1, 2));
        assertThat(juntos.pacto().maximo()).isEqualTo(Map.of(2, 2));
        assertThat(Multiclasse.espacos(List.of(em(Classes.BRUXO, 3))).pacto().maximo()).isEmpty();
        assertThat(Multiclasse.espacos(List.of(em(Classes.BRUXO, 3))).espacos().dePacto()).isTrue();
    }

    // ---------- Dados de vida ----------

    @Test
    void osDadosDeVidaFicamSeparadosPorTamanho() {
        ReservaDeDados reserva = new ReservaDeDados(List.of(new DadosDeVida(10, 3, 0), new DadosDeVida(6, 2, 0)));

        ReservaDeDados depois = reserva.gastar(Map.of(10, 1, 6, 2));

        assertThat(depois.disponiveis()).isEqualTo(2);
        assertThat(depois.porTamanho()).containsExactly(new DadosDeVida(10, 3, 1), new DadosDeVida(6, 2, 2));
        assertThatThrownBy(() -> depois.gastar(Map.of(6, 1))).isInstanceOf(RegraVioladaException.class);
        // Descanso longo: metade do total (5 → 2)
        assertThat(depois.recuperarNoDescansoLongo().disponiveis()).isEqualTo(4);
    }

    // ---------- Idiomas e ferramentas ----------

    @Test
    void juntaOQueCadaFonteDaEDizQuantoFalta() {
        SaberesDoPersonagem s = SaberesDoPersonagem.de(Racas.ALTO_ELFO, br.com.flyrpg.regras.dnd5e.srd.Antecedentes.ACOLITO,
                List.of(em(Classes.LADINO, 1), em(Classes.BARDO, 1)), Set.of("orc", "elfico"), Set.of());

        assertThat(s.idiomasDados()).containsOnlyKeys("comum", "elfico");
        assertThat(s.idiomasEscolhidos()).as("o que já vem da raça não conta").containsExactly("orc");
        assertThat(s.idiomasFaltando()).isEqualTo(2);
        assertThat(s.ferramentasDadas()).containsEntry("ferramentas-de-ladrao", "Ladino");
        assertThat(s.ferramentasFaltando()).as("o bardo de multiclasse ganha um instrumento só").isEqualTo(1);
        assertThat(s.sugeridas()).contains("lira").doesNotContain("ferramentas-de-ferreiro");
    }
}
