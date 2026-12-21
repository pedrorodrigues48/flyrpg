package br.com.flyrpg.campanha.dto;

import br.com.flyrpg.regras.dnd5e.FaixaDePv;
import java.util.List;

/** O Escudo do Mestre: o que ele precisa saber do grupo sem abrir fichas. */
public record EscudoDto(List<Linha> grupo) {

    /**
     * Um personagem do grupo.
     *
     * @param cdDeMagia null se a classe não conjura
     */
    public record Linha(Long membroId, String jogador, Long personagemId, String nome, String classe,
                        String codigoDaClasse, int nivel, int pvAtual, int pvMaximo, int pvTemporarios,
                        FaixaDePv faixa, int classeDeArmadura, int iniciativa, int deslocamento,
                        int percepcaoPassiva, Integer cdDeMagia, List<String> condicoes) {
    }
}
