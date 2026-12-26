package br.com.flyrpg.nivel.dto;

import br.com.flyrpg.personagem.Avanco;
import jakarta.validation.constraints.NotNull;

/** @param avanco MARCOS (sobe quando o mestre diz) ou XP (sobe quando junta a experiência) */
public record PedidoDeAvanco(@NotNull(message = "Escolha marcos ou XP") Avanco avanco) {
}
