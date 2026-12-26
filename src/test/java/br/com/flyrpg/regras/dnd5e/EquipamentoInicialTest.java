package br.com.flyrpg.regras.dnd5e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.SrdDeTeste;
import br.com.flyrpg.conteudo.ArquivoDoSrd;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.EquipamentoInicial.Escolha;
import br.com.flyrpg.regras.dnd5e.Item.Contido;
import br.com.flyrpg.regras.dnd5e.srd.Classes;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class EquipamentoInicialTest {

    private static EquipamentoInicial de(String codigo) {
        return SrdDeTeste.regra("equipamento-inicial", codigo, EquipamentoInicial.class);
    }

    @Test
    void asDozeClassesEOAcolitoSoCitamItensDoCatalogo() {
        Set<String> itens = Stream.of("armas", "equipamentos").flatMap(c -> SrdDeTeste.catalogo(c).stream())
                .map(ArquivoDoSrd.Entrada::codigo).collect(Collectors.toSet());
        List<EquipamentoInicial> todos = SrdDeTeste.catalogo("equipamento-inicial").stream()
                .map(e -> SrdDeTeste.regra(e, EquipamentoInicial.class)).toList();
        assertThat(todos).extracting(EquipamentoInicial::codigo).contains("acolito")
                .containsAll(Classes.todas().stream().map(Classe::codigo).toList()).hasSize(13);
        assertThat(todos).allSatisfy(e -> {
            assertThat(e.itens()).allMatch(i -> itens.contains(i.codigo()));
            assertThat(e.escolhas().stream().flatMap(List::stream)).allSatisfy(o -> {
                assertThat(o.itens()).allMatch(i -> itens.contains(i.codigo()) && i.quantidade() > 0);
                assertThat(o.livre() == null || itens.containsAll(o.livre().codigos())).isTrue();
            });
        });
    }

    @Test
    void oGuerreiroEscolheACotaEAsDuasArmas() {
        assertThat(de("guerreiro").com(List.of(new Escolha(0, null), new Escolha(1, List.of("espada-longa", "espada-longa")),
                new Escolha(1, null), new Escolha(0, null))))
                .containsExactly(new Contido("cota-de-malha", 1), new Contido("espada-longa", 1), new Contido("espada-longa", 1),
                        new Contido("machadinha", 2), new Contido("pacote-de-explorador-de-masmorras", 1));
    }

    /** As 20 flechas da fonte são um pacote de "Flechas (20)" no catálogo. */
    @Test
    void asFlechasVemEmPacote() {
        assertThat(de("patrulheiro").itens()).containsExactly(new Contido("arco-longo", 1), new Contido("flechas", 1));
    }

    /** A lista da fonte e o texto do SRD não batem aqui: vale o texto. */
    @Test
    void aArmaSimplesDoPaladinoECorpoACorpo() {
        assertThat(de("paladino").escolhas().get(1).get(1).livre().codigos()).contains("maca").doesNotContain("arco-curto");
    }

    @Test
    void oClerigoEAvisadoDoQuePedeProficiencia() {
        assertThat(de("clerigo").escolhas().get(0)).extracting(EquipamentoInicial.Opcao::seSouberUsar).containsExactly(false, true);
    }

    @Test
    void recusaOQueNaoEstaNaOpcao() {
        EquipamentoInicial mago = de("mago");
        assertThatThrownBy(() -> mago.com(List.of(new Escolha(0, null)))).hasMessageContaining("3 escolhas, vieram 1");
        assertThatThrownBy(() -> mago.com(List.of(new Escolha(5, null), new Escolha(1, null), new Escolha(1, List.of("placas")))))
                .isInstanceOfSatisfying(RegraVioladaException.class, e -> assertThat(e.erros()).containsExactly(
                        "Essa opção de equipamento não existe em Mago: 5", "Falta escolher um foco arcano",
                        "Essa opção de Mago já vem pronta"));
        assertThatThrownBy(() -> de("acolito").com(List.of(new Escolha(0, List.of("placas")))))
                .hasMessageContaining("Escolha um símbolo sagrado da lista");
    }
}
