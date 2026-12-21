package br.com.flyrpg.agenda.dto;

import br.com.flyrpg.agenda.Periodo;
import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;

/** Um dia da semana (MONDAY...SUNDAY) e um período do dia. */
public record Horario(
        @NotNull(message = "Informe o dia da semana") DayOfWeek dia,
        @NotNull(message = "Informe o período") Periodo periodo) {
}
