package br.com.flyrpg.ataque.dto;

import br.com.flyrpg.dados.Modo;
import br.com.flyrpg.regras.dnd5e.Ataque;
import br.com.flyrpg.regras.dnd5e.PropriedadeDeArma;
import br.com.flyrpg.regras.dnd5e.TipoDeDano;
import java.util.List;

/**
 * @param porAcao       quantos ataques cabem na ação de Atacar
 * @param modo          a vantagem ou desvantagem que vem das condições
 * @param incapacitado  se está assim, não pode atacar
 * @param destruicaoDivina os espaços que ainda tem; null para quem não tem a característica
 */
public record AtaquesDto(int porAcao, Modo modo, boolean incapacitado, List<AtaqueDto> ataques,
                         List<EspacoDaDestruicao> destruicaoDivina) {

    /** Um espaço que o Paladino pode gastar depois de acertar, e quanto ele causa. */
    public record EspacoDaDestruicao(int circulo, boolean dePacto, int disponiveis, String dano) {
    }

    /**
     * Um dano a mais que cabe nesta arma.
     *
     * @param sempre  entra sozinho; os outros a pessoa marca quando valem
     * @param jeitos  em quais jeitos de atacar ele cabe
     */
    public record ExtraDto(String chave, String nome, String dados, TipoDeDano tipo, boolean sempre, List<Ataque.Jeito> jeitos) {
    }

    /**
     * @param modo      o das condições junto com o da própria arma
     * @param criticoEm a partir de que número no d20 é crítico
     * @param jeitosDaDestruicao em quais jeitos de atacar cabe a Destruição Divina
     */
    public record AtaqueDto(String codigo, String nome, boolean proficiente, Modo modo, boolean segundaMao,
                            List<String> propriedades, String especial, List<String> avisos,
                            List<Ataque.Forma> formas, int criticoEm, List<ExtraDto> extras,
                            List<Ataque.Jeito> jeitosDaDestruicao) {

        public static AtaqueDto de(Ataque a, Modo modo, List<ExtraDto> extras, List<Ataque.Jeito> jeitosDaDestruicao) {
            return new AtaqueDto(a.codigo(), a.nome(), a.proficiente(), modo, a.segundaMao(),
                    a.propriedades().stream().map(PropriedadeDeArma::nome).toList(), a.especial(), a.avisos(), a.formas(),
                    a.criticoEm(), extras, jeitosDaDestruicao);
        }
    }
}
