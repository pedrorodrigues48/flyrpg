package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Item.Contido;
import java.util.ArrayList;
import java.util.List;

/**
 * Com o que uma classe ou um antecedente começa.
 *
 * @param itens    o que todo mundo recebe
 * @param po       as peças de ouro
 * @param escolhas em cada uma, a pessoa fica com uma das opções: (a) ou (b)
 */
public record EquipamentoInicial(String codigo, String nome, List<Contido> itens, int po, List<List<Opcao>> escolhas) {

    /**
     * @param livre        o que a pessoa ainda escolhe dentro da opção; null se já vem tudo dito
     * @param seSouberUsar o SRD só dá esta opção a quem tem proficiência (o Clérigo com a cota de malha). É um aviso:
     *                     a proficiência pode vir do domínio, que se escolhe depois de criar
     */
    public record Opcao(List<Contido> itens, Livre livre, boolean seSouberUsar) {
    }

    /** "2 armas marciais": quantas, e entre quais. Pode repetir. */
    public record Livre(int quantidade, String nome, List<String> codigos) {
    }

    /**
     * A resposta de uma escolha.
     *
     * @param opcao  a posição da opção, começando em 0
     * @param livres os códigos do que a opção deixa escolher
     */
    public record Escolha(int opcao, List<String> livres) {

        public Escolha {
            livres = livres == null ? List.of() : List.copyOf(livres);
        }
    }

    /** Tudo o que a pessoa recebe com estas escolhas, na ordem das perguntas. */
    public List<Contido> com(List<Escolha> respostas) {
        List<Escolha> dadas = respostas == null ? List.of() : respostas;
        if (dadas.size() != escolhas.size()) {
            throw new RegraVioladaException(List.of("O equipamento de " + nome + " tem " + escolhas.size()
                    + " escolhas, vieram " + dadas.size()));
        }
        List<Contido> tudo = new ArrayList<>(itens);
        List<String> erros = new ArrayList<>();
        for (int i = 0; i < dadas.size(); i++) {
            Escolha dada = dadas.get(i);
            if (dada.opcao() < 0 || dada.opcao() >= escolhas.get(i).size()) {
                erros.add("Essa opção de equipamento não existe em " + nome + ": " + dada.opcao());
                continue;
            }
            Opcao opcao = escolhas.get(i).get(dada.opcao());
            int pedidas = opcao.livre() == null ? 0 : opcao.livre().quantidade();
            if (dada.livres().size() != pedidas) {
                erros.add(pedidas == 0 ? "Essa opção de " + nome + " já vem pronta" : "Falta escolher " + opcao.livre().nome());
            } else if (pedidas > 0 && !opcao.livre().codigos().containsAll(dada.livres())) {
                erros.add("Escolha " + opcao.livre().nome() + " da lista");
            }
            tudo.addAll(opcao.itens());
            dada.livres().forEach(codigo -> tudo.add(new Contido(codigo, 1)));
        }
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }
        return tudo;
    }
}
