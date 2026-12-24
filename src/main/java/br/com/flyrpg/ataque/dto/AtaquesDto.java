package br.com.flyrpg.ataque.dto;

import br.com.flyrpg.dados.Modo;
import br.com.flyrpg.regras.dnd5e.Ataque;
import br.com.flyrpg.regras.dnd5e.PropriedadeDeArma;
import java.util.List;

/**
 * @param porAcao       quantos ataques cabem na ação de Atacar
 * @param modo          a vantagem ou desvantagem que vem das condições
 * @param incapacitado  se está assim, não pode atacar
 */
public record AtaquesDto(int porAcao, Modo modo, boolean incapacitado, List<AtaqueDto> ataques) {

    /** @param modo o das condições junto com o da própria arma */
    public record AtaqueDto(String codigo, String nome, boolean proficiente, Modo modo, boolean segundaMao,
                            List<String> propriedades, String especial, List<String> avisos,
                            List<Ataque.Forma> formas) {

        public static AtaqueDto de(Ataque a, Modo modo) {
            return new AtaqueDto(a.codigo(), a.nome(), a.proficiente(), modo, a.segundaMao(),
                    a.propriedades().stream().map(PropriedadeDeArma::nome).toList(), a.especial(), a.avisos(), a.formas());
        }
    }
}
