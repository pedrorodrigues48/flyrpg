package br.com.flyrpg.agenda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.flyrpg.agenda.dto.AgendaDto;
import br.com.flyrpg.agenda.dto.Horario;
import java.time.DayOfWeek;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ResumoDaAgendaTest {

    private static final Horario SEX_NOITE = new Horario(DayOfWeek.FRIDAY, Periodo.NOITE);
    private static final Horario SAB_TARDE = new Horario(DayOfWeek.SATURDAY, Periodo.TARDE);
    private static final Horario SAB_NOITE = new Horario(DayOfWeek.SATURDAY, Periodo.NOITE);

    private final Map<Long, String> nomes = Map.of(1L, "Ana", 2L, "Pedro", 3L, "Caio");

    @Test
    void mostraQuemPodeEmCadaHorarioEmOrdemDeSemana() {
        AgendaDto agenda = ResumoDaAgenda.calcular(nomes, Map.of(
                1L, List.of(SAB_NOITE, SEX_NOITE),
                2L, List.of(SEX_NOITE)), 2L);

        assertEquals(List.of(SEX_NOITE, SAB_NOITE), agenda.celulas().stream().map(c -> c.horario()).toList());
        assertEquals(List.of("Ana", "Pedro"), agenda.celulas().get(0).quem());
        assertEquals(List.of("Ana"), agenda.celulas().get(1).quem());
    }

    @Test
    void osMelhoresHorariosSaoOsQueTemMaisGente() {
        AgendaDto agenda = ResumoDaAgenda.calcular(nomes, Map.of(
                1L, List.of(SEX_NOITE, SAB_TARDE),
                2L, List.of(SEX_NOITE),
                3L, List.of(SEX_NOITE, SAB_TARDE)), 1L);

        assertEquals(List.of(SEX_NOITE), agenda.melhores());
        assertTrue(agenda.celulas().get(0).todos());
        assertFalse(agenda.celulas().get(1).todos());
    }

    @Test
    void empateNosMelhoresListaTodosOsEmpatados() {
        AgendaDto agenda = ResumoDaAgenda.calcular(nomes, Map.of(1L, List.of(SEX_NOITE), 2L, List.of(SAB_TARDE)), 1L);

        assertEquals(List.of(SEX_NOITE, SAB_TARDE), agenda.melhores());
    }

    @Test
    void ninguemMarcouNadaNaoTemMelhorHorario() {
        AgendaDto agenda = ResumoDaAgenda.calcular(nomes, Map.of(), 1L);

        assertTrue(agenda.celulas().isEmpty());
        assertTrue(agenda.melhores().isEmpty());
        assertTrue(agenda.meus().isEmpty());
        assertEquals(3, agenda.totalDeMembros());
    }

    @Test
    void osMeusHorariosSaoSoOsDeQuemOlha() {
        AgendaDto agenda = ResumoDaAgenda.calcular(nomes, Map.of(1L, List.of(SEX_NOITE), 2L, List.of(SAB_TARDE)), 2L);

        assertEquals(List.of(SAB_TARDE), agenda.meus());
    }
}
