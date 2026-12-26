package br.com.flyrpg.saber.dto;

import br.com.flyrpg.regras.dnd5e.Atributo;
import java.util.List;
import java.util.Map;

/**
 * Os idiomas e as ferramentas do personagem.
 *
 * @param idiomasFaltando     quantos a raça e o antecedente ainda deixam escolher
 * @param ferramentasFaltando o mesmo, com as da classe
 */
public record SaberesDto(List<Saber> idiomas, int idiomasFaltando, List<Opcao> opcoesDeIdioma,
                         List<Ferramenta> ferramentas, int ferramentasFaltando, List<Opcao> opcoesDeFerramenta) {

    /** @param de de onde veio ("Anão da Colina"); null no que a pessoa escolheu, e só esse dá para tirar */
    public record Saber(String codigo, String nome, String de) {
    }

    /** @param testes o bônus com cada atributo: o mestre diz qual vale */
    public record Ferramenta(String codigo, String nome, String de, boolean especialista, Map<Atributo, Integer> testes) {
    }

    /** @param sugerida se é uma das que a raça ou a classe manda escolher */
    public record Opcao(String codigo, String nome, String grupo, boolean sugerida) {
    }
}
