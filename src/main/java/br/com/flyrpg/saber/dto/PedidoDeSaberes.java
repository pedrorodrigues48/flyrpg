package br.com.flyrpg.saber.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Set;

/** O que a pessoa escolheu ou aprendeu: códigos do SRD, ou o nome escrito por ela. */
public record PedidoDeSaberes(@NotNull(message = "Mande os idiomas")
                              @Size(max = 30, message = "São idiomas demais") Set<String> idiomas,
                              @NotNull(message = "Mande as ferramentas")
                              @Size(max = 30, message = "São ferramentas demais") Set<String> ferramentas) {
}
