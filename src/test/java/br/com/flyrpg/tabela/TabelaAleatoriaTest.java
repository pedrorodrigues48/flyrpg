package br.com.flyrpg.tabela;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.dados.FonteAleatoria;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import java.util.Iterator;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class TabelaAleatoriaTest {

    private static FonteAleatoria dados(Integer... valores) {
        Iterator<Integer> fila = List.of(valores).iterator();
        return faces -> fila.next();
    }

    @Test
    void semFaixaCadaLinhaValeUmNumero() {
        var tabela = TabelaAleatoria.ler("Sol\n\n  Chuva \nNeblina");
        assertThat(tabela.faces()).isEqualTo(3);
        assertThat(tabela.sortear(dados(2))).isEqualTo(new TabelaAleatoria.Sorteado(2, 3, "Chuva"));
    }

    @Test
    void comFaixaALinhaMaiorSaiMais() {
        var tabela = TabelaAleatoria.ler("1-3: Nada\n4 – 5: Lobos\n6: Dragão");
        assertThat(tabela.faces()).isEqualTo(6);
        assertThat(tabela.sortear(dados(3)).texto()).isEqualTo("Nada");
        assertThat(tabela.sortear(dados(4)).texto()).isEqualTo("Lobos");
        assertThat(tabela.sortear(dados(6)).texto()).isEqualTo("Dragão");
    }

    @Test
    void osDadosEntreColchetesSaoRoladosEOsOutrosColchetesFicam() {
        var tabela = TabelaAleatoria.ler("[2d4] lobos e [1d6+1] corvos [à noite]");
        assertThat(tabela.sortear(dados(1, 3, 4, 2)).texto()).isEqualTo("7 lobos e 3 corvos [à noite]");
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "  \n ", "1-3: a\n5: b", "2: a", "1-3: a\nsem faixa", "3-1: a", "1-9999: a", "a [9999d9999] b", "a [d] b"})
    void recusaTabelaErrada(String texto) {
        assertThatThrownBy(() -> TabelaAleatoria.ler(texto)).isInstanceOf(RegraVioladaException.class);
    }
}
