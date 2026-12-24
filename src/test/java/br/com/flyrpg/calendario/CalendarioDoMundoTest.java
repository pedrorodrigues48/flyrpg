package br.com.flyrpg.calendario;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.flyrpg.calendario.CalendarioDoMundo.Data;
import br.com.flyrpg.calendario.CalendarioDoMundo.Mes;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import java.util.List;
import org.junit.jupiter.api.Test;

class CalendarioDoMundoTest {

    /** Um ano de 25 dias, com semana de 4. */
    private static final CalendarioDoMundo MUNDO = new CalendarioDoMundo(
            List.of(new Mes("Degelo", 10), new Mes("Brasa", 12), new Mes("Sombra", 3)), List.of("Um", "Dois", "Três", "Quatro"));

    @Test
    void passaOMesEOAno() {
        assertThat(MUNDO.avancar(new Data(1, 1, 10), 1)).isEqualTo(new Data(1, 2, 1));
        assertThat(MUNDO.avancar(new Data(1, 3, 3), 1)).isEqualTo(new Data(2, 1, 1));
        assertThat(MUNDO.avancar(new Data(5, 2, 7), 250)).isEqualTo(new Data(15, 2, 7));
    }

    @Test
    void voltaNoTempoAteOComecoDoAno1() {
        assertThat(MUNDO.avancar(new Data(2, 1, 1), -1)).isEqualTo(new Data(1, 3, 3));
        assertThatThrownBy(() -> MUNDO.avancar(new Data(1, 1, 1), -1)).isInstanceOf(RegraVioladaException.class);
    }

    @Test
    void irEVoltarDaNoMesmoDia() {
        Data data = new Data(3, 2, 5);
        for (int dias = -50; dias <= 400; dias++) {
            assertThat(MUNDO.avancar(MUNDO.avancar(data, dias), -dias)).isEqualTo(data);
        }
    }

    @Test
    void aSemanaSegueCorridaDeUmMesParaOOutro() {
        assertThat(MUNDO.diaDaSemana(new Data(1, 1, 1))).isZero();
        assertThat(MUNDO.diaDaSemana(new Data(1, 2, 1))).isEqualTo(2); // 10 dias depois
        assertThat(MUNDO.escrever(new Data(1, 2, 1))).isEqualTo("Três, 1 de Brasa de 1");
        assertThat(new CalendarioDoMundo(MUNDO.meses(), List.of()).escrever(new Data(7, 3, 2))).isEqualTo("2 de Sombra de 7");
    }

    @Test
    void dataQueDeixouDeExistirVaiParaAMaisProxima() {
        assertThat(MUNDO.encaixar(new Data(4, 9, 5))).isEqualTo(new Data(4, 3, 3));
        assertThat(MUNDO.encaixar(new Data(4, 1, 30))).isEqualTo(new Data(4, 1, 10));
        assertThat(MUNDO.encaixar(new Data(4, 2, 2))).isEqualTo(new Data(4, 2, 2));
    }

    @Test
    void recusaCalendarioEDataImpossiveis() {
        assertThatThrownBy(() -> new CalendarioDoMundo(List.of(), List.of())).isInstanceOf(RegraVioladaException.class);
        assertThatThrownBy(() -> new CalendarioDoMundo(List.of(new Mes("A", 0)), List.of())).isInstanceOf(RegraVioladaException.class);
        assertThatThrownBy(() -> new CalendarioDoMundo(List.of(new Mes(" ", 9)), List.of())).isInstanceOf(RegraVioladaException.class);
        assertThatThrownBy(() -> new CalendarioDoMundo(List.of(new Mes("A", 9)), List.of(""))).isInstanceOf(RegraVioladaException.class);
        assertThatThrownBy(() -> MUNDO.conferir(new Data(1, 1, 11))).hasMessageContaining("Degelo tem 10 dias");
        assertThatThrownBy(() -> MUNDO.conferir(new Data(0, 1, 1))).isInstanceOf(RegraVioladaException.class);
        assertThatThrownBy(() -> MUNDO.conferir(new Data(1, 4, 1))).isInstanceOf(RegraVioladaException.class);
    }
}
