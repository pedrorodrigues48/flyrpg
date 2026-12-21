package br.com.flyrpg.diario.dto;

import br.com.flyrpg.diario.Anotacao;
import java.time.Instant;

public record AnotacaoDto(Long id, String titulo, String texto, Instant criadoEm, Instant atualizadoEm) {

    public static AnotacaoDto de(Anotacao anotacao) {
        return new AnotacaoDto(anotacao.getId(), anotacao.getTitulo(), anotacao.getTexto(),
                anotacao.getCriadoEm(), anotacao.getAtualizadoEm());
    }
}
