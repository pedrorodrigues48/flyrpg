package br.com.flyrpg.condicao.dto;

import br.com.flyrpg.dados.Modo;
import br.com.flyrpg.regras.dnd5e.Condicao;
import java.util.List;

/**
 * Como o personagem está agora: PV, condições e o efeito delas nas rolagens.
 *
 * @param dadosDeVida  um por tamanho de dado: quem tem mais de uma classe pode ter dois
 * @param deslocamento o deslocamento da ficha depois das condições e da exaustão
 */
public record EstadoDto(Pv pv, List<DadosDeVida> dadosDeVida, List<CondicaoDto> condicoes, int exaustao,
                        boolean incapacitado, int deslocamento, Modos modos, boolean inspiracao) {

    /** @param maximo o PV máximo depois da exaustão (no nível 4, cai pela metade) */
    public record Pv(int atual, int maximo, int temporarios, boolean caido, boolean estavel, boolean morto,
                     int sucessosContraMorte, int falhasContraMorte) {
    }

    public record DadosDeVida(int faces, int total, int disponiveis) {
    }

    public record CondicaoDto(Condicao codigo, String nome) {
    }

    /** Vantagem, desvantagem ou normal, pelas condições. */
    public record Modos(Modo ataques, Modo testes, Modo ataquesContraDePerto, Modo ataquesContraDeLonge,
                        boolean acertoDePertoViraCritico) {
    }
}
