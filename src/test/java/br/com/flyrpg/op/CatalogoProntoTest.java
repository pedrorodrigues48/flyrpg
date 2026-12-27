package br.com.flyrpg.op;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.dados.ExpressaoDeDados;
import br.com.flyrpg.regras.op.Classe;
import br.com.flyrpg.regras.op.Condicao;
import br.com.flyrpg.regras.op.ConteudoProprio;
import br.com.flyrpg.regras.op.Efeito;
import br.com.flyrpg.regras.op.HabilidadeDaClasse;
import br.com.flyrpg.regras.op.ItemDoAgente;
import br.com.flyrpg.regras.op.OrigemDoAgente;
import br.com.flyrpg.regras.op.Pericia;
import br.com.flyrpg.regras.op.Poder;
import br.com.flyrpg.regras.op.Proficiencia;
import br.com.flyrpg.regras.op.Requisito;
import br.com.flyrpg.regras.op.Trilha;
import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ArrayNode;
import tools.jackson.databind.node.ObjectNode;

/** Confere os arquivos de resources/op: nada pela metade, nada que o motor não entenda. */
class CatalogoProntoTest {

    private final CatalogoPronto catalogo = CatalogoPronto.UNICO;

    @Test
    void todaOrigemDaDuasPericiasMenosAmnesico() {
        assertThat(catalogo.origens()).hasSize(26).allSatisfy(o -> {
            assertThat(o.pericias()).hasSize(o.codigo().equals("amnesico") ? 0 : OrigemDoAgente.PERICIAS);
            assertThat(o.poder().nome()).isNotBlank();
        });
    }

    @Test
    void cadaClasseTemCincoTrilhasComQuatroHabilidades() {
        for (Classe classe : Classe.values()) {
            assertThat(catalogo.trilhas()).filteredOn(t -> t.classe() == classe).hasSize(5);
        }
        assertThat(catalogo.trilhas()).allSatisfy(t -> assertThat(t.habilidades())
                .extracting(Trilha.HabilidadeDeTrilha::nex).containsExactly(10, 40, 65, 99));
    }

    @Test
    void todoRitualTemCirculoEElemento() {
        assertThat(catalogo.rituais()).hasSize(85).allSatisfy(r -> {
            assertThat(r.circulo()).isBetween(1, 4);
            assertThat(r.elemento()).isNotNull();
            if (r.dano() != null) {
                assertThat(ExpressaoDeDados.ler(r.dano().dados())).isNotNull();
            }
        });
    }

    @Test
    void todaArmaTemDanoCriticoEProficiencia() {
        assertThat(catalogo.armas()).allSatisfy(a -> {
            assertThat(ExpressaoDeDados.ler(a.dano())).isNotNull();
            assertThat(a.margem()).isBetween(18, 20);
            assertThat(a.multiplicador()).isBetween(2, 4);
            assertThat(a.proficiencia()).isNotNull();
            assertThat(a.uso()).isNotNull();
        });
    }

    @Test
    void oMotorEntendeTodosOsRequisitos() {
        List<String> formas = List.of("NEX \\d+%", "\\p{L}+ \\d", "treinado em .+", "(um|dois) poder(es)? de \\p{L}+");
        assertThat(catalogo.poderes()).filteredOn(p -> p.requisito() != null).allSatisfy(p -> {
            for (String parte : p.requisito().split(", ")) {
                assertThat(formas.stream().anyMatch(parte::matches)
                        || catalogo.poder(Requisito.codigo(parte.replace(" no mesmo elemento", ""))).isPresent())
                        .as("%s pede '%s'", p.nome(), parte).isTrue();
            }
        });
    }

    @Test
    void todoEfeitoTemAlvoValido() {
        List<Efeito> efeitos = Stream.of(catalogo.origens().stream().flatMap(o -> o.efeitos().stream()),
                catalogo.poderes().stream().flatMap(p -> p.efeitos().stream()),
                catalogo.itens().stream().flatMap(i -> i.efeitos().stream()),
                catalogo.trilhas().stream().flatMap(t -> t.habilidades().stream()).flatMap(h -> h.efeitos().stream()))
                .flatMap(s -> s).toList();
        assertThat(efeitos).isNotEmpty().allSatisfy(e -> {
            assertThat(e.tipo()).isNotNull();
            if (e.tipo() == Efeito.Tipo.PERICIA) {
                assertThat(Arrays.stream(Pericia.values()).map(Enum::name)).contains(e.alvo());
            } else if (e.tipo() == Efeito.Tipo.PROFICIENCIA) {
                assertThat(Arrays.stream(Proficiencia.values()).map(Enum::name)).contains(e.alvo());
            } else {
                assertThat(e.alvo()).isNull();
            }
        });
    }

    /** Não são Conteúdo Open Game: a descrição se lê no livro. */
    @Test
    void rituaisEPoderesParanormaisVemSemDescricao() {
        assertThat(catalogo.rituais()).isNotEmpty().allSatisfy(r -> assertThat(r.descricao()).as(r.nome()).isEmpty());
        assertThat(catalogo.poderes()).filteredOn(p -> p.tipo() == Poder.Tipo.PARANORMAL).isNotEmpty()
                .allSatisfy(p -> assertThat(p.descricao()).as(p.nome()).isEmpty());
        assertThat(catalogo.itens()).filteredOn(i -> i.tipo() == ItemDoAgente.Tipo.PARANORMAL).isNotEmpty()
                .allSatisfy(i -> assertThat(i.descricao()).as(i.nome()).isEmpty());
    }

    /** O resto traz o texto do livro, sem nada do cenário nem de Sanidade. */
    @Test
    void osTextosDoLivroEstaoLimpos() {
        List<String> textos = Stream.of(catalogo.origens().stream().flatMap(o -> Stream.of(o.descricao(), o.poder().descricao())),
                Arrays.stream(Condicao.values()).map(catalogo::descricao),
                Arrays.stream(Classe.values()).flatMap(c -> Stream.of(catalogo.descricao(c), catalogo.descricaoDaHabilidade(c, 1))),
                catalogo.poderes().stream().map(Poder::descricao), catalogo.itens().stream().map(ItemDoAgente::descricao),
                catalogo.trilhas().stream().flatMap(t -> Stream.concat(Stream.of(t.descricao()),
                        t.habilidades().stream().map(Trilha.HabilidadeDeTrilha::descricao))))
                .flatMap(s -> s).filter(t -> !t.isEmpty()).toList();
        assertThat(textos).hasSizeGreaterThan(180).allSatisfy(t -> assertThat(t)
                .doesNotContainPattern("[\\x00-\\x08\\x0e-\\x1f]|<|&\\w+;|@\\w+\\[|\\bOrdem\\b|Ordo Realitas|Outro Lado|Membrana|Sanidade|dano mental"));
    }

    /** O nome é como o script acha o texto na fonte: tem de ser o mesmo do motor. */
    @Test
    void todaCondicaoEClasseTemASuaLinha() {
        JsonMapper json = JsonMapper.builder().build();
        JsonNode condicoes = json.readTree(getClass().getResourceAsStream("/op/condicoes.json"));
        assertThat(condicoes.valueStream().map(c -> c.get("codigo").asString() + " " + c.get("nome").asString()))
                .containsExactlyElementsOf(Arrays.stream(Condicao.values()).map(c -> c + " " + c.nome()).toList());
        JsonNode classes = json.readTree(getClass().getResourceAsStream("/op/classes.json"));
        assertThat(classes.valueStream().map(c -> c.get("codigo").asString() + " " + c.get("nome").asString() + " "
                + c.get("habilidade").get("nome").asString()))
                .containsExactlyElementsOf(Arrays.stream(Classe.values())
                        .map(c -> c + " " + c.nome() + " " + HabilidadeDaClasse.nome(c)).toList());
    }

    @Test
    void oOcultistaMostraSoOCirculoMaximo() {
        assertThat(catalogo.descricao(Classe.OCULTISTA)).isEmpty();
        assertThat(catalogo.descricaoDaHabilidade(Classe.OCULTISTA, 1)).isEqualTo("Círculo máximo: 1º");
        assertThat(catalogo.descricaoDaHabilidade(Classe.OCULTISTA, 20)).isEqualTo("Círculo máximo: 4º");
    }

    /** Trocar um texto não pode mudar uma conta: tudo o que não é descrição está guardado em src/test/resources/op. */
    @Test
    void osNumerosDoCatalogoSaoOsGuardados() throws IOException {
        JsonMapper json = JsonMapper.builder().build();
        JsonNode guardados = json.readTree(getClass().getResourceAsStream("/op/catalogo-sem-textos.json"));
        for (String arquivo : List.of("origens", "poderes", "trilhas", "rituais", "armas", "itens", "prontos")) {
            ArrayNode agora = (ArrayNode) json.readTree(getClass().getResourceAsStream("/op/" + arquivo + ".json"));
            agora.findParents("descricao").forEach(n -> ((ObjectNode) n).remove("descricao"));
            if (arquivo.equals("prontos")) {
                agora.forEach(p -> ((ObjectNode) p.get("agente")).remove("nome"));
            }
            JsonNode esperados = guardados.get(arquivo);
            assertThat(agora.size()).as(arquivo).isEqualTo(esperados.size());
            for (int i = 0; i < agora.size(); i++) {
                assertThat(agora.get(i)).as(arquivo).isEqualTo(esperados.get(i));
            }
        }
    }

    /** Duplicar o que já vem pronto é o jeito mais fácil de criar: nenhuma cópia pode ser recusada. */
    @Test
    void tudoOQueVemProntoPassariaNaConferenciaDeQuemCria() {
        assertThat(catalogo.armas()).allSatisfy(a -> assertThat(ConteudoProprio.erros(a)).isEmpty());
        assertThat(catalogo.rituais()).allSatisfy(r -> assertThat(ConteudoProprio.erros(r)).isEmpty());
        String soDaqui = "Um dos efeitos não existe para conteúdo próprio";
        assertThat(catalogo.origens()).allSatisfy(o -> assertThat(ConteudoProprio.erros(o)).isSubsetOf(soDaqui));
        assertThat(catalogo.poderes()).allSatisfy(p -> assertThat(ConteudoProprio.erros(p)).isSubsetOf(soDaqui));
        assertThat(catalogo.trilhas()).allSatisfy(t -> assertThat(ConteudoProprio.erros(t)).isSubsetOf(soDaqui));
        assertThat(catalogo.itens()).allSatisfy(i -> assertThat(ConteudoProprio.erros(i)).isSubsetOf(soDaqui));
    }
}
