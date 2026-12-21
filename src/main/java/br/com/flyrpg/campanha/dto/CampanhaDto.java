package br.com.flyrpg.campanha.dto;

import br.com.flyrpg.campanha.Papel;
import br.com.flyrpg.regras.Sistema;
import java.util.List;

/** A campanha aberta, vista por quem pediu: o mestre primeiro, depois os jogadores. */
public record CampanhaDto(Long id, String nome, String descricao, Sistema sistema, Papel meuPapel,
                          List<MembroDto> membros) {

    public record MembroDto(Long id, String nome, Papel papel, boolean souEu) {
    }
}
