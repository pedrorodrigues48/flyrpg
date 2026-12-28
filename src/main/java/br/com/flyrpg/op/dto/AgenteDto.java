package br.com.flyrpg.op.dto;

import br.com.flyrpg.regras.op.Agente;
import br.com.flyrpg.regras.op.ArmaDoAgente;
import br.com.flyrpg.regras.op.FichaDoAgente;
import br.com.flyrpg.regras.op.HabilidadeDaClasse;
import br.com.flyrpg.regras.op.Ritual;
import br.com.flyrpg.regras.op.SubidaDeNex;
import java.util.List;
import java.util.Map;

/**
 * O agente inteiro, com tudo o que a tela mostra: as escolhas, as contas e os textos.
 *
 * @param escolhas   o que está marcado na ficha
 * @param ficha      as contas
 * @param proximoNex o que o próximo passo pede; null no 99%
 * @param dtParaEstabilizar a do teste de Medicina de quem socorre; cada socorro na cena deixa o próximo mais difícil
 * @param dtParaAcalmar a do teste de Diplomacia
 * @param nexLiberadoAte até que NEX o mestre já deu; null se não há nada para escolher
 */
public record AgenteDto(long id, String nome, String nomeDaClasse, String origem, String trilha, Agente escolhas,
                        FichaDoAgente ficha, List<HabilidadeDto> habilidades, List<HabilidadeDaClasse.Uso> usosDaClasse,
                        List<RitualNaFichaDto> rituais, List<ItemNaFichaDto> itens, List<CondicaoNaFichaDto> condicoes,
                        SubidaDeNex.Proximo proximoNex, boolean podeDesfazer, int dtParaEstabilizar,
                        int dtParaAcalmar, Integer nexLiberadoAte) {

    /**
     * @param de      "Origem", "Combatente", "Trilha", "Poder" ou "Poder paranormal"
     * @param doSistema não foi criada por ninguém: sem descrição, a tela manda ler no livro
     */
    public record HabilidadeDto(String de, String nome, String custo, String descricao, boolean doSistema) {
    }

    /** @param custos o PE de cada forma que o ritual tem, já com o que o agente paga a mais ou a menos */
    public record RitualNaFichaDto(Ritual ritual, Map<Ritual.Forma, Integer> custos, int dt) {
    }

    public record ItemNaFichaDto(Agente.ItemNaMochila item, String tipo, String descricao, ArmaDoAgente arma,
                                 boolean pedePericia) {
    }

    public record CondicaoNaFichaDto(String codigo, String nome, String descricao) {
    }
}
