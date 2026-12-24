package br.com.flyrpg.tesouro.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.Set;

/**
 * @param membros    quem recebe
 * @param xp         quanto cada um ganha (já dividido); 0 para não dar XP
 * @param inspiracao se cada um ganha inspiração
 */
public record PedidoDeRecompensa(@NotEmpty Set<Long> membros, @Min(0) @Max(1_000_000) int xp, boolean inspiracao,
                                 @Size(max = 120) String descricao) {

    public PedidoDeRecompensa {
        descricao = descricao == null ? "" : descricao.strip();
    }
}
