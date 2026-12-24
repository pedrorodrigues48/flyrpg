package br.com.flyrpg.calendario.dto;

import br.com.flyrpg.calendario.CalendarioDoMundo.Data;
import br.com.flyrpg.calendario.CalendarioDoMundo.Mes;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/** @param hoje a data atual no mundo do jogo */
public record PedidoDeCalendario(List<Mes> meses, List<String> semana, @NotNull(message = "Informe a data de hoje") Data hoje) {
}
