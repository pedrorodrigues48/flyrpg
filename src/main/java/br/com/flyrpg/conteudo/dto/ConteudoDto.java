package br.com.flyrpg.conteudo.dto;

import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.regras.dnd5e.Efeito;
import java.util.List;
import java.util.Map;

/**
 * Um conteúdo como quem pediu enxerga.
 *
 * @param origem para a etiqueta: do SRD, meu, ou de outra pessoa numa campanha minha
 */
public record ConteudoDto(Long id, TipoDeConteudo tipo, String codigo, String nome, DeOnde origem, String fonte,
                          Map<String, Object> dados, List<Efeito> efeitos) {

    public enum DeOnde { SRD, MEU, CAMPANHA }
}
