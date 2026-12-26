package br.com.flyrpg.sistema;

import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.regras.FaixaDePv;
import br.com.flyrpg.regras.Sistema;
import java.util.List;

/**
 * O que o portal pergunta a qualquer sistema de RPG para mostrar um personagem na campanha, no combate e nas listas.
 * O que só um sistema tem (moedas, Sanidade...) não entra aqui: fica nas telas e nos serviços dele.
 */
public interface SistemaDeRpg {

    Sistema sistema();

    Resumo resumo(Personagem personagem);

    /** Os números são do mestre e do dono; os outros veem só a faixa. Quem pergunta é que esconde. */
    Vida vida(Personagem personagem);

    /** O que um ataque precisa alcançar: a CA, a Defesa. */
    int defesa(Personagem personagem);

    /** O que soma no teste de iniciativa. */
    int iniciativa(Personagem personagem);

    List<CondicaoMarcada> condicoes(Personagem personagem);

    /**
     * @param origem        "Anão da Colina", "Investigador"
     * @param classe        "Guerreiro 3 / Mago 2", "Especialista"
     * @param codigoDaClasse para o brasão
     * @param nivel         o nível ou o NEX
     */
    record Resumo(String origem, String classe, String codigoDaClasse, int nivel) {
    }

    record Vida(int atual, int maximo, int temporarios, FaixaDePv faixa) {
    }

    /** @param codigo null na que não se marca pelo nome, como a exaustão */
    record CondicaoMarcada(String codigo, String nome) {
    }
}
