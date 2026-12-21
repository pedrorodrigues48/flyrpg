package br.com.flyrpg.personagem.dto;

import br.com.flyrpg.regras.dnd5e.Atributo;
import br.com.flyrpg.regras.dnd5e.MetodoDeAtributos;
import br.com.flyrpg.regras.dnd5e.PedidoDeCriacao;
import br.com.flyrpg.regras.dnd5e.Pericia;
import java.util.List;
import java.util.Set;

/**
 * O JSON de POST /api/personagens. Quem confere as regras (perícias da classe,
 * compra de pontos...) é o CriadorDePersonagem, que devolve todos os erros juntos.
 *
 * @param atributos            os valores antes dos bônus da raça
 * @param rolagemDeAtributosId só no método ROLAGEM: a rolagem feita no servidor
 * @param atributosDaRaca      os que ganham +1 por escolha (ex.: Meio-Elfo escolhe 2)
 */
public record PedidoDePersonagem(String nome, String raca, String classe, String antecedente,
                                 MetodoDeAtributos metodo, AtributosDto atributos,
                                 Long rolagemDeAtributosId,
                                 Set<Pericia> periciasDaClasse, Set<Pericia> periciasDaRaca,
                                 Set<Atributo> atributosDaRaca) {

    public PedidoDeCriacao paraRegras(List<Integer> valoresRolados) {
        return new PedidoDeCriacao(nome, raca, classe, antecedente, metodo,
                atributos == null ? null : atributos.paraRegras(),
                valoresRolados, periciasDaClasse, periciasDaRaca, atributosDaRaca);
    }
}
