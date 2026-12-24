package br.com.flyrpg.tabela.dto;

import br.com.flyrpg.tabela.TabelaAleatoria;
import br.com.flyrpg.tabela.TabelaSalva;

/** @param faces o dado da tabela: 8 = d8 */
public record TabelaDto(Long id, String nome, String texto, int faces) {

    public static TabelaDto de(TabelaSalva tabela) {
        return new TabelaDto(tabela.getId(), tabela.getNome(), tabela.getTexto(), TabelaAleatoria.ler(tabela.getTexto()).faces());
    }
}
