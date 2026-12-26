package br.com.flyrpg.regras.op;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.regras.op.SubidaDeNex.Pedido;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SubidaDeNexTest {

    private static final Livro LIVRO = UmAgente.LIVRO;

    @Test
    void aos10EscolheATrilhaDaClasse() {
        Agente agente = UmAgente.de(Classe.COMBATENTE).pronto();
        assertThat(SubidaDeNex.proximo(agente).escolheTrilha()).isTrue();
        assertThat(subir(agente, trilha("guerreiro")).trilha()).isEqualTo("guerreiro");
        assertThatThrownBy(() -> subir(agente, trilha("tecnico"))).hasMessageContaining("outra classe");
        assertThatThrownBy(() -> subir(agente, nada())).hasMessage("Escolha a trilha");
    }

    @Test
    void oPvOPeEASanidadeSobemJunto() {
        Agente ferido = UmAgente.de(Classe.COMBATENTE).pronto();
        ferido = ferido.comRecursos(ferido.recursos().sofrerDano(10));
        Agente depois = subir(ferido, trilha("guerreiro"));
        assertThat(depois.recursos()).isEqualTo(new Recursos(18, 0, 6, 15, Beira.LONGE, Beira.LONGE));
    }

    @Test
    void aos15EscolheUmPoderDaClasseComORequisito() {
        Agente agente = UmAgente.de(Classe.COMBATENTE).nex(10).trilha("guerreiro").pronto();
        assertThat(subir(agente, poder("golpe-pesado")).temPoder("golpe-pesado")).isTrue();
        assertThatThrownBy(() -> subir(agente, poder("hacker"))).hasMessageContaining("não é da sua classe");
        assertThatThrownBy(() -> subir(agente, poder("combate-defensivo"))).hasMessage("Combate Defensivo pede Intelecto 2");
        assertThatThrownBy(() -> subir(agente, poder("protecao-pesada"))).hasMessageContaining("NEX 30%");
    }

    @Test
    void naoRepeteOPoder() {
        Agente agente = UmAgente.de(Classe.COMBATENTE).nex(25).trilha("guerreiro").poder("golpe-pesado").pronto();
        assertThatThrownBy(() -> subir(agente, poder("golpe-pesado"))).hasMessage("Você já tem Golpe Pesado");
    }

    @Test
    void transcenderTrazUmPoderParanormalENaoDaSanidade() {
        Agente agente = UmAgente.de(Classe.COMBATENTE).nex(10).trilha("guerreiro").pronto();
        Agente depois = subir(agente, new Pedido(null, "transcender", "sangue-de-ferro", null, null, null, null, null));
        assertThat(depois.temPoder("sangue-de-ferro")).isTrue();
        assertThat(depois.recursos().sanidade()).isEqualTo(agente.recursos().sanidade());
        assertThatThrownBy(() -> subir(agente, new Pedido(null, "transcender", "golpe-de-sorte", null, null, null, null, null)))
                .hasMessage("Golpe de Sorte pede um poder de Energia");
    }

    @Test
    void aprenderRitualEnsinaUmDe1Circulo() {
        Agente agente = UmAgente.de(Classe.COMBATENTE).nex(10).trilha("guerreiro").pronto();
        String ritual = ritual(1, 0);
        Agente depois = subir(agente, new Pedido(null, "transcender", "aprender-ritual", null, null, null, null, List.of(ritual)));
        assertThat(depois.rituais()).containsExactly(ritual);
        assertThatThrownBy(() -> subir(agente, new Pedido(null, "transcender", "aprender-ritual", null, null, null, null,
                List.of(ritual(2, 0))))).hasMessageContaining("seu máximo é o 1º");
    }

    @Test
    void aos20Aumenta1Atributo() {
        Agente agente = UmAgente.de(Classe.COMBATENTE).nex(15).pronto();
        Agente depois = subir(agente, atributo(Atributo.VIGOR, null));
        assertThat(depois.atributos().vigor()).isEqualTo(3);
        // Vale para trás: 1 PV a mais por passo, além do passo novo
        assertThat(depois.recursos().pv()).isEqualTo(20 + 4 * 3 + 3 * 4);
        assertThatThrownBy(() -> subir(agente, nada())).hasMessage("Escolha o atributo que aumenta");
        Agente noMaximo = UmAgente.de(Classe.COMBATENTE).nex(15).atributos(1, 5, 1, 1, 1).pronto();
        assertThatThrownBy(() -> subir(noMaximo, atributo(Atributo.FORCA, null))).hasMessage("Força já está em 5, o máximo");
    }

    @Test
    void maisIntelectoTreinaUmaPericia() {
        Agente agente = UmAgente.de(Classe.COMBATENTE).nex(15).pronto();
        assertThat(subir(agente, atributo(Atributo.INTELECTO, Pericia.MEDICINA)).treinoEm(Pericia.MEDICINA)).isEqualTo(Treino.TREINADO);
        assertThatThrownBy(() -> subir(agente, atributo(Atributo.INTELECTO, null))).hasMessageContaining("escolha qual");
    }

    @Test
    void aos35CombatenteSobe2MaisIntelectoPericias() {
        Agente agente = UmAgente.de(Classe.COMBATENTE).nex(30)
                .treino(Treino.TREINADO, Pericia.LUTA, Pericia.REFLEXOS, Pericia.TATICA, Pericia.CRIME).pronto();
        assertThat(SubidaDeNex.proximo(agente).graus()).isEqualTo(3);
        Agente depois = subir(agente, pericias(Pericia.LUTA, Pericia.REFLEXOS, Pericia.TATICA));
        assertThat(depois.treinoEm(Pericia.LUTA)).isEqualTo(Treino.VETERANO);
        assertThat(depois.treinoEm(Pericia.CRIME)).isEqualTo(Treino.TREINADO);
        assertThatThrownBy(() -> subir(agente, pericias(Pericia.LUTA, Pericia.REFLEXOS, Pericia.MEDICINA)))
                .hasMessage("Medicina não é treinada");
    }

    @Test
    void osGrausDeCadaClasse() {
        assertThat(Classe.COMBATENTE.grausPorAumento(1)).isEqualTo(3);
        assertThat(Classe.ESPECIALISTA.grausPorAumento(1)).isEqualTo(6);
        assertThat(Classe.OCULTISTA.grausPorAumento(1)).isEqualTo(4);
    }

    @Test
    void treinamentoEmPericiaRespeitaONexDoGrau() {
        Agente agente = UmAgente.de(Classe.COMBATENTE).nex(10).trilha("guerreiro").treino(Treino.TREINADO, Pericia.LUTA).pronto();
        Agente depois = subir(agente, treinamento(Pericia.MEDICINA, Pericia.CRIME));
        assertThat(depois.treinoEm(Pericia.MEDICINA)).isEqualTo(Treino.TREINADO);
        assertThatThrownBy(() -> subir(agente, treinamento(Pericia.LUTA, Pericia.CRIME)))
                .hasMessage("Luta só chega a veterano no NEX 35%");
    }

    @Test
    void aVersatilidadeEUmPoderOuOComecoDeOutraTrilha() {
        Agente agente = UmAgente.de(Classe.COMBATENTE).nex(45).trilha("guerreiro").pronto();
        Agente outra = subir(agente, new Pedido("tropa-de-choque", null, null, null, Atributo.FORCA, null, null, null));
        assertThat(outra.trilhaVersatil()).isEqualTo("tropa-de-choque");
        assertThat(outra.trilha()).isEqualTo("guerreiro");
        Agente comPoder = subir(agente, new Pedido(null, "golpe-pesado", null, null, Atributo.FORCA, null, null, null));
        assertThat(comPoder.temPoder("golpe-pesado")).isTrue();
        assertThatThrownBy(() -> subir(agente, new Pedido("guerreiro", null, null, null, Atributo.FORCA, null, null, null)))
                .hasMessageContaining("outra trilha");
    }

    @Test
    void oOcultistaAprendeUmRitualPorNex() {
        Agente agente = UmAgente.de(Classe.OCULTISTA).nex(20).pronto();
        assertThat(SubidaDeNex.proximo(agente).rituais()).isEqualTo(1);
        assertThat(subir(agente, new Pedido(null, null, null, null, null, null, null, List.of(ritual(2, 0)))).rituais()).hasSize(1);
        assertThatThrownBy(() -> subir(agente, new Pedido(null, null, null, null, null, null, null, List.of(ritual(3, 0)))))
                .hasMessageContaining("3º círculo");
    }

    @Test
    void do99NaoPassa() {
        assertThatThrownBy(() -> SubidaDeNex.proximo(UmAgente.de(Classe.COMBATENTE).nex(99).pronto()))
                .hasMessage("O agente já está no NEX 99%");
    }

    @Test
    void osRequisitosSeparamOuEE() {
        Agente soLuta = UmAgente.de(Classe.COMBATENTE).treino(Treino.TREINADO, Pericia.LUTA).pronto();
        assertThat(Requisito.oQueFalta("treinado em Luta ou Pontaria", soLuta, LIVRO)).isEmpty();
        assertThat(Requisito.oQueFalta("treinado em Luta e Pontaria", soLuta, LIVRO)).hasSize(1);
        assertThat(Requisito.oQueFalta("coisa que só o mestre sabe", soLuta, LIVRO)).isEmpty();
    }

    @Test
    void asOpcoesDizemOQueFaltaEmCadaPoder() {
        Agente agente = UmAgente.de(Classe.COMBATENTE).nex(10).trilha("guerreiro").pronto();
        SubidaDeNex.Opcoes opcoes = SubidaDeNex.opcoes(agente, LIVRO);
        assertThat(opcoes.poderes().get("golpe-pesado").falta()).isEmpty();
        assertThat(opcoes.poderes().get("combate-defensivo").falta()).containsExactly("Intelecto 2");
        assertThat(opcoes.poderes().get("golpe-de-sorte").falta()).containsExactly("um poder de Energia");
        assertThat(opcoes.poderes().get("treinamento-em-pericia").pede()).isEqualTo(Poder.Escolha.PERICIAS);
        assertThat(opcoes.poderes()).doesNotContainKey("hacker");
        assertThat(opcoes.circulo()).isEqualTo(1);
        // No 35% quem é treinado já chega a veterano; antes, só as destreinadas sobem
        assertThat(opcoes.periciasQueSobem()).noneMatch(p -> agente.treinoEm(p) == Treino.TREINADO);
        assertThat(SubidaDeNex.opcoes(UmAgente.de(Classe.COMBATENTE).nex(30).trilha("guerreiro").pronto(), LIVRO).periciasQueSobem())
                .hasSize(Pericia.values().length);
    }

    @Test
    void oPoderDeElementoPedeUmElemento() {
        Agente agente = UmAgente.de(Classe.OCULTISTA).nex(10).trilha("graduado").pronto();
        String novo = ritual(1, 0);
        assertThatThrownBy(() -> subir(agente, new Pedido(null, "especialista-em-elemento", null, null, null, null, null, List.of(novo))))
                .hasMessageContaining("pede um elemento");
        assertThat(subir(agente, new Pedido(null, "especialista-em-elemento", null, "MORTE", null, null, null, List.of(novo)))
                .poderes()).extracting(Agente.PoderEscolhido::escolha).containsExactly("MORTE");
    }

    private static Agente subir(Agente agente, Pedido pedido) {
        return SubidaDeNex.subir(agente, pedido, LIVRO);
    }

    private static Pedido nada() {
        return new Pedido(null, null, null, null, null, null, null, null);
    }

    private static Pedido trilha(String codigo) {
        return new Pedido(codigo, null, null, null, null, null, null, null);
    }

    private static Pedido poder(String codigo) {
        return new Pedido(null, codigo, null, null, null, null, null, null);
    }

    private static Pedido treinamento(Pericia... pericias) {
        return new Pedido(null, "treinamento-em-pericia", null, null, null, Set.of(pericias), null, null);
    }

    private static Pedido atributo(Atributo atributo, Pericia nova) {
        return new Pedido(null, null, null, null, atributo, null, nova, null);
    }

    private static Pedido pericias(Pericia... pericias) {
        return new Pedido(null, null, null, null, null, Set.of(pericias), null, null);
    }

    private static String ritual(int circulo, int qual) {
        return br.com.flyrpg.op.CatalogoPronto.UNICO.rituais().stream().filter(r -> r.circulo() == circulo)
                .map(Ritual::codigo).toList().get(qual);
    }
}
