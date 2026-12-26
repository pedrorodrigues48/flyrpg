package br.com.flyrpg.op;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.dados.ExpressaoDeDados;
import br.com.flyrpg.regras.op.Classe;
import br.com.flyrpg.regras.op.ConteudoProprio;
import br.com.flyrpg.regras.op.Efeito;
import br.com.flyrpg.regras.op.OrigemDoAgente;
import br.com.flyrpg.regras.op.Pericia;
import br.com.flyrpg.regras.op.Proficiencia;
import br.com.flyrpg.regras.op.Requisito;
import br.com.flyrpg.regras.op.Trilha;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/** Confere os arquivos de resources/op: nada pela metade, nada que o motor não entenda. */
class CatalogoProntoTest {

    private final CatalogoPronto catalogo = CatalogoPronto.UNICO;

    @Test
    void todaOrigemDaDuasPericiasMenosAmnesico() {
        assertThat(catalogo.origens()).hasSize(26).allSatisfy(o -> {
            assertThat(o.pericias()).hasSize(o.codigo().equals("amnesico") ? 0 : OrigemDoAgente.PERICIAS);
            assertThat(o.descricao()).isNotBlank();
            assertThat(o.poder().descricao()).isNotBlank();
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
    void todoRitualTemCirculoCustoEDescricao() {
        assertThat(catalogo.rituais()).hasSize(85).allSatisfy(r -> {
            assertThat(r.circulo()).isBetween(1, 4);
            assertThat(r.elemento()).isNotNull();
            assertThat(r.descricao()).isNotBlank();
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
