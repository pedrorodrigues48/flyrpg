package br.com.flyrpg.magia.dto;

import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.Magia;
import br.com.flyrpg.regras.dnd5e.srd.Magias;
import java.util.List;

/**
 * A parte de magia da ficha.
 *
 * @param cd             CD das salvaguardas contra as magias do personagem
 * @param limiteDeMagias quantas pode preparar (ou conhecer) agora
 * @param dePacto        Bruxo: os espaços voltam no descanso curto
 */
public record MagiasDto(String classe, Atributo atributo, int cd, int bonusDeAtaque, boolean prepara,
                        int limiteDeTruques, int limiteDeMagias,
                        List<MagiaDto> truques, List<MagiaDto> magias,
                        List<EspacoDto> espacos, boolean dePacto, MagiaDto concentrandoEm) {

    public record MagiaDto(String codigo, String nome, int circulo, boolean concentracao, boolean ritual) {

        public static MagiaDto de(Magia magia) {
            return new MagiaDto(magia.codigo(), magia.nome(), magia.circulo(), magia.concentracao(), magia.ritual());
        }

        /** A magia do SRD com este código, ou null quando não há código (ou ele não existe). */
        public static MagiaDto doCodigo(String codigo) {
            return codigo == null ? null : Magias.porCodigo(codigo).map(MagiaDto::de).orElse(null);
        }
    }

    public record EspacoDto(int circulo, int maximo, int disponiveis) {
    }
}
