package br.com.flyrpg.combate.dto;

import br.com.flyrpg.regras.dnd5e.Defesa;
import br.com.flyrpg.regras.dnd5e.TipoDeDano;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Set;

/**
 * O mestre aplica o dano num golpe só. As defesas dos monstros o servidor já conhece.
 *
 * @param golpe   o que ele tem de especial: arma mágica, de prata, magia...
 * @param critico conta duas falhas contra a morte em quem já está a 0 PV
 */
public record PedidoDeDano(
        @NotEmpty(message = "Escolha pelo menos um alvo") @Size(max = 60, message = "Até 60 alvos por vez")
        List<@Valid @NotNull Alvo> alvos,
        @NotEmpty(message = "Informe o dano") @Size(max = 12, message = "Até 12 danos por vez")
        List<@Valid @NotNull Valor> danos,
        Set<Defesa.Qualidade> golpe,
        boolean critico) {

    /**
     * @param metade passou na salvaguarda e sofre metade
     * @param ajuste uma defesa a mais, para o que o sistema não sabe (a fúria do bárbaro, uma magia); null se não tem
     */
    public record Alvo(long combatenteId, boolean metade, Defesa.Tipo ajuste) {
    }

    /**
     * @param tipo   null se não importa
     * @param metade só esta parte cai pela metade: o veneno de uma mordida, para quem passou na salvaguarda
     */
    public record Valor(@Min(value = 0, message = "O dano não pode ser negativo")
                        @Max(value = 9999, message = "O dano vai até 9999") int valor, TipoDeDano tipo, boolean metade) {
    }

    public PedidoDeDano {
        golpe = golpe == null ? Set.of() : golpe;
    }
}
