package br.com.flyrpg.regras.dnd5e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.SrdDeTeste;
import br.com.flyrpg.regras.dnd5e.Habilidade.DanoDaHabilidade;
import br.com.flyrpg.regras.dnd5e.Habilidade.DanoDaHabilidade.Quando;
import br.com.flyrpg.regras.dnd5e.Habilidade.Salvaguarda;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class HabilidadeTest {

    private static Habilidade com(String nome, Integer ataque, Salvaguarda salvaguarda) {
        return new Habilidade(nome, null, " ", null, ataque, salvaguarda, null);
    }

    @Test
    void oCriticoDobraOsDadosDoAtaqueMasNaoOsDaSalvaguarda() {
        assertThat(new DanoDaHabilidade("1d6+2", TipoDeDano.CORTANTE, null).expressao(true)).isEqualTo("2d6+2");
        assertThat(new DanoDaHabilidade("2d6", TipoDeDano.VENENO, Quando.SALVAGUARDA).expressao(true)).isEqualTo("2d6");
        assertThat(new DanoDaHabilidade("1", TipoDeDano.PERFURANTE, null).expressao(true)).isEqualTo("1");
    }

    @Test
    void semDizerNadaEhUmaAcaoQueSePodeUsarSempre() {
        Habilidade mordida = com(" Mordida ", 4, null);
        assertThat(mordida.nome()).isEqualTo("Mordida");
        assertThat(mordida.onde()).isEqualTo(Habilidade.Onde.ACAO);
        assertThat(mordida.uso()).isNull();
        assertThat(mordida.erros()).isEmpty();
    }

    @Test
    void recusaOQueNaoDaParaRolar() {
        assertThatThrownBy(() -> new DanoDaHabilidade("muito", null, null)).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new DanoDaHabilidade(" ", null, null)).isInstanceOf(IllegalArgumentException.class);
        // 60d6 passa sozinho, mas no crítico seriam 120 dados
        assertThatThrownBy(() -> new DanoDaHabilidade("60d6", null, null)).isInstanceOf(IllegalArgumentException.class);
        assertThat(com("", null, null).erros()).hasSize(1);
        assertThat(com("Mordida", 31, new Salvaguarda(Atributo.FORCA, 0, null)).erros()).hasSize(2);
    }

    @Test
    void oMonstroConfereOsProprios() {
        assertThat(monstro(Map.of()).erros()).isEmpty();
        assertThat(monstro(Map.of("voo", 900)).erros()).containsExactly("O deslocamento vai de 0 a 150 m");
        assertThat(monstro(Map.of("salvaguardas", Map.of("FORCA", 99))).erros()).hasSize(1);
        assertThat(monstro(Map.of("habilidades", Collections.nCopies(41, Map.of("nome", "Mordida")))).erros()).hasSize(1);
        assertThat(monstro(Map.of("habilidades", List.of(Map.of("nome", " ")))).erros()).hasSize(1);
    }

    /** Os monstros criados antes de existirem os campos novos só têm estes. */
    private static Monstro monstro(Map<String, Object> aMais) {
        Map<String, Object> dados = new HashMap<>(Map.of("tamanho", "Médio", "tipo", "Fera", "classeDeArmadura", 12, "pv", 5,
                "deslocamento", 30, "nd", "1/8", "acoes", "Mordida. +4 para acertar.",
                "atributos", Map.of("forca", 10, "destreza", 10, "constituicao", 10, "inteligencia", 10, "sabedoria", 10, "carisma", 10)));
        dados.putAll(aMais);
        return SrdDeTeste.regra(new br.com.flyrpg.conteudo.ArquivoDoSrd.Entrada("x", "X", null, dados, java.util.List.of()), Monstro.class);
    }
}
