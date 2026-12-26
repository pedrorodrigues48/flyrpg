package br.com.flyrpg.conteudo;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.flyrpg.conteudo.Mudancas.Mudanca;
import br.com.flyrpg.regras.dnd5e.Efeito;
import br.com.flyrpg.regras.dnd5e.TipoDeEfeito;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MudancasTest {

    @Test
    void semMudancaNaoTemAviso() {
        assertThat(Mudancas.entre(Map.of("nome", "Arpão", "preco", 8), Map.of("nome", "Arpão", "preco", 8.0))).isEmpty();
    }

    @Test
    void dizOCampoEOAntesEODepois() {
        assertThat(Mudancas.entre(
                Map.of("arma", Map.of("dano", "1d6", "tipoDeDano", "PERFURANTE")),
                Map.of("arma", Map.of("dano", "3d6", "tipoDeDano", "NECROTICO"))))
                .containsExactlyInAnyOrder(new Mudanca("Arma › Dano", "1d6", "3d6"),
                        new Mudanca("Arma › Tipo de dano", "perfurante", "necrótico"));
    }

    @Test
    void vazioNaoEZeroSaoAMesmaCoisa() {
        Map<String, Object> depois = new HashMap<>();
        depois.put("descricao", null);
        depois.put("ativavel", false);
        depois.put("nivel", 0);
        depois.put("pericias", List.of());
        depois.put("preco", Map.of("quantidade", 0));
        assertThat(Mudancas.entre(Map.of("descricao", ""), depois)).isEmpty();
    }

    @Test
    void oQueEntraEOQueSaiFicamComUmLadoVazio() {
        assertThat(Mudancas.entre(Map.of("descricao", "Brilha."), Map.of("magico", Map.of("raridade", "RARO"))))
                .containsExactlyInAnyOrder(new Mudanca("Descrição", "Brilha.", ""),
                        new Mudanca("Item mágico › Raridade", "", "raro"));
    }

    /** Pôr uma ação no começo não pode parecer que todas mudaram. */
    @Test
    void aListaComNomesSeComparaPeloNome() {
        Map<String, Object> mordida = Map.of("nome", "Mordida", "ataque", 4);
        Map<String, Object> garra = Map.of("nome", "Garra", "ataque", 6);
        assertThat(Mudancas.entre(Map.of("habilidades", List.of(mordida)), Map.of("habilidades", List.of(garra, mordida))))
                .containsExactly(new Mudanca("Habilidades › Garra › Ataque", "", "6"));
    }

    @Test
    void asDistanciasSaemEmMetros() {
        assertThat(Mudancas.entre(Map.of("deslocamento", 25), Map.of("deslocamento", 40)))
                .containsExactly(new Mudanca("Deslocamento", "7,5 m", "12 m"));
        assertThat(Mudancas.entre(Map.of("area", Map.of("tamanho", 15)), Map.of("area", Map.of("tamanho", 30))))
                .containsExactly(new Mudanca("Área › Tamanho", "4,5 m", "9 m"));
    }

    @Test
    void osEfeitosTambemContam() {
        var antes = new RetratoDoConteudo("Anel", null, Map.of(), List.of(new Efeito(TipoDeEfeito.CA, null, 1)));
        var depois = new RetratoDoConteudo("Anel", "", Map.of(), List.of(new Efeito(TipoDeEfeito.CA, null, 5),
                new Efeito(TipoDeEfeito.RESISTENCIA, "FOGO", null), new Efeito(TipoDeEfeito.DESLOCAMENTO, null, 10)));
        assertThat(Mudancas.entre(antes.campos(), depois.campos())).containsExactly(
                new Mudanca("Efeitos › CA › Valor", "1", "5"),
                new Mudanca("Efeitos › Resistência fogo › Valor", "", "sim"),
                new Mudanca("Efeitos › Deslocamento › Valor", "", "3 m"));
    }
}
