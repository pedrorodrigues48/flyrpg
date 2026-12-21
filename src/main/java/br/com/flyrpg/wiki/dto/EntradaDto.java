package br.com.flyrpg.wiki.dto;

import br.com.flyrpg.wiki.Entrada;
import br.com.flyrpg.wiki.TipoDeEntrada;
import java.time.Instant;

/** @param notasDoMestre só o mestre recebe; para os jogadores vem null */
public record EntradaDto(Long id, TipoDeEntrada tipo, String titulo, String texto, String notasDoMestre,
                         boolean revelada, String quando, Integer ordem, Instant atualizadoEm) {

    public static EntradaDto de(Entrada e, boolean souMestre) {
        return new EntradaDto(e.getId(), e.getTipo(), e.getTitulo(), e.getTexto(),
                souMestre ? e.getNotasDoMestre() : null, e.isRevelada(), e.getQuando(), e.getOrdem(),
                e.getAtualizadoEm());
    }
}
