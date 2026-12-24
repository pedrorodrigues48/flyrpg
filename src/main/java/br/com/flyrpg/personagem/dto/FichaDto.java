package br.com.flyrpg.personagem.dto;

import br.com.flyrpg.regras.dnd5e.Experiencia;
import br.com.flyrpg.regras.dnd5e.Ficha;
import br.com.flyrpg.regras.dnd5e.ProgressaoDeClasse;
import br.com.flyrpg.regras.dnd5e.Subclasse;
import java.util.List;

/**
 * O personagem, tudo o que as regras calcularam a partir dele e o que muda se ele subir de nível.
 *
 * @param proximoNivel o que o próximo nível traz; nulo no nível máximo
 */
public record FichaDto(PersonagemDto personagem, Ficha ficha, ProximoNivel proximoNivel) {

    /**
     * O que a classe dá no próximo nível, pra tela saber o que perguntar antes de subir.
     *
     * @param daAumentoDeAtributo se a subida pede a escolha do Aumento de Valor de Atributo
     */
    public record ProximoNivel(int nivel, boolean daAumentoDeAtributo, List<String> ganhos) {

        /** O próximo nível de quem está em {@code nivelAtual}, ou nulo se já está no máximo. */
        public static ProximoNivel depoisDo(int nivelAtual, ProgressaoDeClasse progressao, Subclasse subclasse) {
            int nivel = nivelAtual + 1;
            if (nivel > Experiencia.NIVEL_MAXIMO) {
                return null;
            }
            return new ProximoNivel(nivel, progressao.daAumentoNo(nivel), progressao.ganhosNo(nivel, subclasse));
        }
    }
}
