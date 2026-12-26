package br.com.flyrpg.magia.dto;

import br.com.flyrpg.personagem.dto.Referencia;
import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.EscolaDeMagia;
import br.com.flyrpg.regras.dnd5e.Magia;
import br.com.flyrpg.regras.dnd5e.RolagemDaMagia;
import br.com.flyrpg.regras.dnd5e.TipoDeDano;
import java.util.List;

/**
 * A parte de magia da ficha.
 *
 * @param classes        as classes dele que conjuram; esta resposta é a de uma delas
 * @param pacto          os espaços de pacto de quem também tem os comuns; senão, null
 * @param circuloMaximo  o maior círculo que pode aprender nesta classe; os espaços podem ir além disso
 * @param cd             CD das salvaguardas contra as magias do personagem
 * @param limiteDeMagias quantas pode preparar (ou conhecer) agora
 * @param sempre         as que uma característica deixa sempre preparadas; não contam no limite
 * @param semEspaco      códigos das que dá para conjurar sem gastar espaço (peça com círculo 0)
 * @param naLista        códigos que a subclasse põe na lista da classe
 * @param dePacto        Bruxo: os espaços voltam no descanso curto
 */
public record MagiasDto(List<Referencia> classes, String classe, Atributo atributo, int cd, int bonusDeAtaque, boolean prepara,
                        int limiteDeTruques, int limiteDeMagias,
                        List<MagiaDto> truques, List<MagiaDto> magias,
                        List<MagiaDto> sempre, List<String> semEspaco, List<String> naLista,
                        List<EspacoDto> espacos, boolean dePacto, EspacoDto pacto, int circuloMaximo, MagiaDto concentrandoEm) {

    /** @param formas o que a magia rola em cada círculo que este personagem alcança, já com as contas dele */
    public record MagiaDto(String codigo, String nome, int circulo, EscolaDeMagia escola, boolean concentracao,
                           boolean ritual, String tempo, String alcance, String duracao, String componentes,
                           String material, String descricao, String emCirculosMaiores, Magia.Ataque ataque,
                           Magia.Salvaguarda salvaguarda, Magia.Area area, boolean rolaDepois, List<FormaDto> formas) {

        public static MagiaDto de(Magia m, List<FormaDto> formas) {
            return new MagiaDto(m.codigo(), m.nome(), m.circulo(), m.escola(), m.concentracao(), m.ritual(), m.tempo(),
                    m.alcance(), m.duracao(), m.componentes(), m.material(), m.descricao(), m.emCirculosMaiores(),
                    m.ataque(), m.salvaguarda(), m.area(), m.rolaDepois(), formas);
        }
    }

    /** @param vezes quantos ataques, cada um com o próprio dano */
    public record FormaDto(int circulo, int vezes, List<PrevistaDto> rolagens) {
    }

    public record PrevistaDto(RolagemDaMagia.OQue oQue, String dados, TipoDeDano tipo) {
    }

    public record EspacoDto(int circulo, int maximo, int disponiveis) {
    }
}
