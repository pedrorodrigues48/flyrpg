package br.com.flyrpg.agenda.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/** Todos os horários em que a pessoa pode jogar; substitui os que ela marcou antes. */
public record PedidoDeAgenda(@NotNull(message = "Envie a lista de horários") @Valid List<Horario> horarios) {
}
