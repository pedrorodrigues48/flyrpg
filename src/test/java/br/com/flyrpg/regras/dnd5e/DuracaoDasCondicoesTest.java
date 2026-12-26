package br.com.flyrpg.regras.dnd5e;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class DuracaoDasCondicoesTest {

    @Test
    void desceNoFimDoTurnoEAcabaNoZero() {
        var duracoes = DuracaoDasCondicoes.NENHUMA.com(Condicao.CEGO, 1).com(Condicao.ENVENENADO, 2);
        var primeiro = duracoes.fimDoTurno();
        assertThat(primeiro.acabaram()).containsExactly(Condicao.CEGO);
        assertThat(primeiro.restam().rodadas()).isEqualTo(Map.of(Condicao.ENVENENADO, 1));

        var segundo = primeiro.restam().fimDoTurno();
        assertThat(segundo.acabaram()).containsExactly(Condicao.ENVENENADO);
        assertThat(segundo.restam()).isEqualTo(DuracaoDasCondicoes.NENHUMA);
        assertThat(segundo.restam().fimDoTurno().acabaram()).isEmpty();
    }

    @Test
    void semNumeroDuraAteAlguemTirar() {
        var duracoes = DuracaoDasCondicoes.NENHUMA.com(Condicao.CEGO, 3).com(Condicao.CEGO, null);
        assertThat(duracoes.rodadas()).isEmpty();
    }

    @Test
    void esqueceADaCondicaoQueJaSaiu() {
        var duracoes = DuracaoDasCondicoes.NENHUMA.com(Condicao.CEGO, 3).com(Condicao.CAIDO, 3);
        assertThat(duracoes.soDe(Set.of(Condicao.CAIDO)).rodadas()).containsOnlyKeys(Condicao.CAIDO);
    }

    @Test
    void aDuracaoTemLimite() {
        assertThatThrownBy(() -> DuracaoDasCondicoes.NENHUMA.com(Condicao.CEGO, 0)).isInstanceOf(RegraVioladaException.class);
        assertThatThrownBy(() -> DuracaoDasCondicoes.NENHUMA.com(Condicao.CEGO, 101)).isInstanceOf(RegraVioladaException.class);
    }
}
