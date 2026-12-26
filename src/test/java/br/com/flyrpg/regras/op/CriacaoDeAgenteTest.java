package br.com.flyrpg.regras.op;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.regras.op.Agente.ItemNaMochila;
import br.com.flyrpg.regras.op.CriacaoDeAgente.Pedido;
import br.com.flyrpg.regras.op.CriacaoDeAgente.Pericias;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class CriacaoDeAgenteTest {

    private static final Livro LIVRO = UmAgente.LIVRO;
    private static final Atributos ATRIBUTOS = new Atributos(2, 2, 2, 2, 1);

    @Test
    void combatenteEscolheEntreDuasEMais1MaisIntelecto() {
        Pericias p = CriacaoDeAgente.pericias(Classe.COMBATENTE, origem("academico"), 2);
        assertThat(p.escolhas()).containsExactly(Set.of(Pericia.LUTA, Pericia.PONTARIA), Set.of(Pericia.FORTITUDE, Pericia.REFLEXOS));
        assertThat(p.total()).isEqualTo(2 + 1 + 2);
        assertThat(p.daOrigem()).containsExactlyInAnyOrder(Pericia.CIENCIAS, Pericia.INVESTIGACAO);
    }

    @Test
    void especialistaEscolhe7MaisIntelecto() {
        assertThat(CriacaoDeAgente.pericias(Classe.ESPECIALISTA, origem("academico"), 2).total()).isEqualTo(9);
    }

    @Test
    void ocultistaJaTemDuasEEscolhe3MaisIntelecto() {
        Pericias p = CriacaoDeAgente.pericias(Classe.OCULTISTA, origem("academico"), 2);
        assertThat(p.daClasse()).containsExactlyInAnyOrder(Pericia.OCULTISMO, Pericia.VONTADE);
        assertThat(p.total()).isEqualTo(5);
    }

    @Test
    void periciaRepetidaViraEscolhaLivre() {
        // Cultista Arrependido já dá Ocultismo
        assertThat(CriacaoDeAgente.pericias(Classe.OCULTISTA, origem("cultista-arrependido"), 2).total()).isEqualTo(6);
        // Amnésico: quem escolhe as duas é o mestre
        assertThat(CriacaoDeAgente.pericias(Classe.OCULTISTA, origem("amnesico"), 2).total()).isEqualTo(7);
    }

    @Test
    void criaComTudoCheio() {
        Agente agente = CriacaoDeAgente.criar(combatente(Pericia.LUTA, Pericia.REFLEXOS, Pericia.ATLETISMO, Pericia.TATICA,
                Pericia.PERCEPCAO), LIVRO);
        assertThat(agente.passo()).isEqualTo(1);
        assertThat(agente.treinos()).hasSize(7).containsEntry(Pericia.CIENCIAS, Treino.TREINADO);
        assertThat(agente.recursos()).isEqualTo(new Recursos(21, 0, 4, 12, Beira.LONGE, Beira.LONGE));
    }

    @Test
    void recusaPericiasErradasEDizTudoDeUmaVez() {
        assertThatThrownBy(() -> CriacaoDeAgente.criar(combatente(Pericia.ATLETISMO, Pericia.TATICA), LIVRO))
                .hasMessageContaining("Luta").hasMessageContaining("Fortitude")
                .hasMessageContaining("Escolha 5 perícias; você marcou 2");
        assertThatThrownBy(() -> CriacaoDeAgente.criar(combatente(Pericia.LUTA, Pericia.REFLEXOS, Pericia.ATLETISMO,
                Pericia.TATICA, Pericia.CIENCIAS), LIVRO)).hasMessageContaining("já tem pela origem");
    }

    @Test
    void oPeritoValeParaDuasTreinadasMenosLutaEPontaria() {
        assertThat(CriacaoDeAgente.errosDoPerito(Classe.ESPECIALISTA, Set.of(Pericia.CRIME, Pericia.MEDICINA),
                Set.of(Pericia.CRIME, Pericia.MEDICINA))).isEmpty();
        assertThat(CriacaoDeAgente.errosDoPerito(Classe.ESPECIALISTA, Set.of(Pericia.LUTA), Set.of()))
                .containsExactly("Escolha duas perícias para o Perito", "O Perito não vale para Luta nem Pontaria",
                        "As perícias do Perito precisam ser treinadas");
    }

    @Test
    void ocultistaComecaComTresRituaisDe1Circulo() {
        List<String> primeiros = rituais(1);
        assertThat(CriacaoDeAgente.criar(ocultista(primeiros.subList(0, 3)), LIVRO).rituais()).hasSize(3);
        assertThatThrownBy(() -> CriacaoDeAgente.criar(ocultista(primeiros.subList(0, 2)), LIVRO)).hasMessage("Escolha 3 rituais");
        assertThatThrownBy(() -> CriacaoDeAgente.criar(ocultista(rituais(2).subList(0, 3)), LIVRO)).hasMessageContaining("2º círculo");
    }

    @Test
    void cultistaArrependidoComecaComUmPoderParanormal() {
        Set<Pericia> pericias = Set.of(Pericia.LUTA, Pericia.REFLEXOS, Pericia.ATLETISMO, Pericia.TATICA, Pericia.PERCEPCAO);
        assertThatThrownBy(() -> CriacaoDeAgente.criar(new Pedido(null, ATRIBUTOS, "cultista-arrependido", Classe.COMBATENTE,
                pericias, null, null, null, null), LIVRO)).hasMessageContaining("poder paranormal");
        Agente agente = CriacaoDeAgente.criar(new Pedido(null, ATRIBUTOS, "cultista-arrependido", Classe.COMBATENTE,
                pericias, null, null, "sangue-de-ferro", null), LIVRO);
        assertThat(agente.recursos().sanidade()).isEqualTo(6);
        assertThat(agente.recursos().pv()).isEqualTo(23);
    }

    @Test
    void oRecrutaLevaDoisItensDeCategoriaI() {
        Set<Pericia> pericias = Set.of(Pericia.LUTA, Pericia.REFLEXOS, Pericia.ATLETISMO, Pericia.TATICA, Pericia.PERCEPCAO);
        List<ItemNaMochila> tres = List.of(item(1), item(1), item(1));
        assertThatThrownBy(() -> CriacaoDeAgente.criar(new Pedido(null, ATRIBUTOS, "academico", Classe.COMBATENTE, pericias,
                null, null, null, tres), LIVRO)).hasMessage("Como recruta, você leva até 2 itens de categoria I");
        assertThatThrownBy(() -> CriacaoDeAgente.criar(new Pedido(null, ATRIBUTOS, "academico", Classe.COMBATENTE, pericias,
                null, null, null, List.of(item(2))), LIVRO)).hasMessage("Como recruta, você não leva item de categoria II");
    }

    private static Pedido combatente(Pericia... pericias) {
        return new Pedido("Teste", ATRIBUTOS, "academico", Classe.COMBATENTE, Set.of(pericias), null, null, null, null);
    }

    private static Pedido ocultista(List<String> rituais) {
        return new Pedido("Teste", ATRIBUTOS, "academico", Classe.OCULTISTA, Set.of(Pericia.LUTA, Pericia.REFLEXOS,
                Pericia.ATLETISMO, Pericia.RELIGIAO, Pericia.PERCEPCAO), null, rituais, null, null);
    }

    private static List<String> rituais(int circulo) {
        return br.com.flyrpg.op.CatalogoPronto.UNICO.rituais().stream().filter(r -> r.circulo() == circulo)
                .map(Ritual::codigo).toList();
    }

    private static ItemNaMochila item(int categoria) {
        return new ItemNaMochila("x", null, "Coisa", 1, 1, categoria, false, null, null);
    }

    private static OrigemDoAgente origem(String codigo) {
        return LIVRO.origem(codigo).orElseThrow();
    }
}
