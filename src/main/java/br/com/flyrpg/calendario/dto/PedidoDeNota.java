package br.com.flyrpg.calendario.dto;

import br.com.flyrpg.calendario.CalendarioDoMundo.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PedidoDeNota(@NotNull(message = "Informe o dia") Data data,
                           @NotBlank(message = "Escreva o que acontece")
                           @Size(max = 300, message = "A nota pode ter até 300 letras") String texto,
                           boolean revelada) {
}
