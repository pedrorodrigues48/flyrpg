package br.com.flyrpg.wiki.dto;

import br.com.flyrpg.wiki.TipoDeEntrada;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * @param revelada       os jogadores só veem as reveladas
 * @param notasDoMestre  segredos: só o mestre lê
 * @param quando         só nos eventos: o momento na história, em texto livre
 * @param ordem          só nos eventos: a posição na linha do tempo (menor primeiro)
 */
public record PedidoDeEntrada(
        @NotNull(message = "Informe o tipo: NPC, LUGAR, FACCAO ou EVENTO") TipoDeEntrada tipo,

        @NotBlank(message = "Dê um título à entrada") @Size(max = 120, message = "O título pode ter até 120 caracteres")
        @Schema(example = "Gundren Rockseeker")
        String titulo,

        @Size(max = 20_000, message = "O texto pode ter até 20 mil caracteres") String texto,

        @Size(max = 20_000, message = "As notas podem ter até 20 mil caracteres") String notasDoMestre,

        boolean revelada,

        @Size(max = 80, message = "O momento pode ter até 80 caracteres") String quando,

        Integer ordem) {

    public PedidoDeEntrada {
        titulo = titulo == null ? null : titulo.strip();
        texto = texto == null ? "" : texto;
        notasDoMestre = notasDoMestre == null ? "" : notasDoMestre;
        quando = quando == null ? "" : quando.strip();
    }
}
