package br.com.flyrpg.nivel.dto;

import br.com.flyrpg.personagem.Avanco;
import br.com.flyrpg.personagem.dto.Referencia;
import java.util.List;

/**
 * Onde o personagem está e o que pode escolher ao subir.
 *
 * @param xpDoProximo   o XP que o próximo nível pede; null no 20
 * @param podeSubir     falso no nível 20 ou, no avanço por XP, enquanto falta XP
 * @param podeDesfazer  se o último nível foi ganho com o retrato de antes guardado
 */
public record NivelDto(int nivel, Avanco avanco, int xp, Integer xpDoProximo, boolean podeSubir, boolean podeDesfazer,
                       List<OpcaoDeClasse> opcoes) {

    /**
     * @param nivelNaClasse o nível que terá nesta classe se subir nela
     * @param nova          se ainda não tem esta classe
     * @param motivos       por que não pode entrar nela; vazio se pode
     */
    public record OpcaoDeClasse(String codigo, String nome, int dadoDeVida, int nivelNaClasse, boolean nova,
                                boolean daAumentoDeAtributo, List<String> ganhos, int periciasAEscolher,
                                List<Referencia> opcoesDePericia, List<String> motivos) {
    }
}
