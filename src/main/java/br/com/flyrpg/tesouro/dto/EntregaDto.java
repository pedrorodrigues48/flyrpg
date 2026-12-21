package br.com.flyrpg.tesouro.dto;

import br.com.flyrpg.tesouro.Entrega;
import java.time.Instant;

public record EntregaDto(Long id, String personagem, String descricao, String entregue, Instant criadoEm) {

    public static EntregaDto de(Entrega e) {
        return new EntregaDto(e.getId(), e.getPersonagem(), e.getDescricao(), e.getEntregue(), e.getCriadoEm());
    }
}
