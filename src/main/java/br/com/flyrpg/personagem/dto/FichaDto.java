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

        /** @param naClasse o nível que já tem nessa classe: é ele que diz o que vem */
        public static ProximoNivel depoisDo(int nivelAtual, int naClasse, ProgressaoDeClasse progressao, Subclasse subclasse) {
            if (nivelAtual >= Experiencia.NIVEL_MAXIMO) {
                return null;
            }
            return new ProximoNivel(nivelAtual + 1, progressao.daAumentoNo(naClasse + 1),
                    progressao.ganhosNo(naClasse + 1, subclasse));
        }
    }
}
