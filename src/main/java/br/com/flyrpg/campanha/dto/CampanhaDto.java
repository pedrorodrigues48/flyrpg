package br.com.flyrpg.campanha.dto;

import br.com.flyrpg.campanha.Papel;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.dnd5e.FaixaDePv;
import java.util.List;

/**
 * A campanha aberta, vista por quem pediu: o mestre primeiro, depois os jogadores.
 *
 * @param codigoDeConvite só o mestre recebe; para os jogadores vem null
 */
public record CampanhaDto(Long id, String nome, String descricao, Sistema sistema, Papel meuPapel,
                          String codigoDeConvite, List<MembroDto> membros) {

    /** @param personagem com quem a pessoa joga; null para o mestre ou para quem ainda não escolheu */
    public record MembroDto(Long id, String nome, Papel papel, boolean souEu, PersonagemNaMesaDto personagem) {
    }

    /** O cartão do personagem na mesa. */
    public record PersonagemNaMesaDto(Long id, String nome, String raca, String classe, String codigoDaClasse,
                                      int nivel, int classeDeArmadura, PvNaMesa pv, List<String> condicoes,
                                      boolean temRetrato) {
    }

    /** Os números vêm só para o mestre e para o dono; os outros recebem apenas a faixa (o resto vem null). */
    public record PvNaMesa(FaixaDePv faixa, Integer atual, Integer maximo, Integer temporarios) {
    }
}
