package br.com.flyrpg.regras;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DuracaoDasCondicoesTest {

    @Test
    void desceNoFimDoTurnoEAcabaNoZero() {
        var duracoes = DuracaoDasCondicoes.NENHUMA.com("CEGO", 1).com("ENVENENADO", 2);
        var primeiro = duracoes.fimDoTurno();
        assertThat(primeiro.acabaram()).containsExactly("CEGO");
        assertThat(primeiro.restam().rodadas()).isEqualTo(Map.of("ENVENENADO", 1));

        var segundo = primeiro.restam().fimDoTurno();
        assertThat(segundo.acabaram()).containsExactly("ENVENENADO");
        assertThat(segundo.restam()).isEqualTo(DuracaoDasCondicoes.NENHUMA);
        assertThat(segundo.restam().fimDoTurno().acabaram()).isEmpty();
    }

    @Test
    void semNumeroDuraAteAlguemTirar() {
        var duracoes = DuracaoDasCondicoes.NENHUMA.com("CEGO", 3).com("CEGO", null);
        assertThat(duracoes.rodadas()).isEmpty();
    }

    @Test
    void esqueceADaCondicaoQueJaSaiu() {
        var duracoes = DuracaoDasCondicoes.NENHUMA.com("CEGO", 3).com("CAIDO", 3);
        assertThat(duracoes.soDe(Set.of("CAIDO")).rodadas()).containsOnlyKeys("CAIDO");
    }

    @Test
    void aDuracaoTemLimite() {
        assertThatThrownBy(() -> DuracaoDasCondicoes.NENHUMA.com("CEGO", 0)).isInstanceOf(RegraVioladaException.class);
        assertThatThrownBy(() -> DuracaoDasCondicoes.NENHUMA.com("CEGO", 101)).isInstanceOf(RegraVioladaException.class);
    }
}
