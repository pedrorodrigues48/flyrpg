package br.com.flyrpg.regras.op;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tudo o que se escolhe e se marca numa ficha. O que se calcula fica na {@link FichaDoAgente}.
 *
 * @param trilhaVersatil a trilha de onde veio a habilidade da Versatilidade; null se foi um poder
 * @param peritas        as duas do Perito, no especialista
 * @param nexLiberado    quantos passos de NEX o mestre deu e a pessoa ainda não escolheu
 */
public record Agente(String conceito, Classe classe, int passo, Atributos atributos, String origem, String trilha,
                     String trilhaVersatil, Map<Pericia, Treino> treinos, Set<Pericia> peritas,
                     List<PoderEscolhido> poderes, List<String> rituais, List<ItemNaMochila> itens, int prestigio,
                     Recursos recursos, Set<Condicao> condicoes, int nexLiberado) {

    /**
     * @param passo   em que NEX foi escolhido
     * @param escolha o elemento, a perícia ou o ritual, nos poderes que pedem um
     */
    public record PoderEscolhido(String codigo, int passo, String escolha) {
    }

    /**
     * O nome, os espaços e a categoria ficam copiados: valem para o item livre e para o que deixou de existir.
     *
     * @param codigo  no catálogo; null é um item livre, escrito à mão
     * @param emUso   vestido ou na mão
     * @param pericia a que a vestimenta ou o utensílio ajuda
     */
    public record ItemNaMochila(String id, String codigo, String nome, int quantidade, int espacos, int categoria,
                                boolean emUso, Pericia pericia, String nota) {
    }

    public Agente {
        treinos = treinos == null ? Map.of() : Map.copyOf(treinos);
        peritas = peritas == null ? Set.of() : Set.copyOf(peritas);
        poderes = poderes == null ? List.of() : List.copyOf(poderes);
        rituais = rituais == null ? List.of() : List.copyOf(rituais);
        itens = itens == null ? List.of() : List.copyOf(itens);
        condicoes = condicoes == null ? Set.of() : Set.copyOf(condicoes);
    }

    /** Sem NEX liberado pelo mestre. */
    public Agente(String conceito, Classe classe, int passo, Atributos atributos, String origem, String trilha,
                  String trilhaVersatil, Map<Pericia, Treino> treinos, Set<Pericia> peritas,
                  List<PoderEscolhido> poderes, List<String> rituais, List<ItemNaMochila> itens, int prestigio,
                  Recursos recursos, Set<Condicao> condicoes) {
        this(conceito, classe, passo, atributos, origem, trilha, trilhaVersatil, treinos, peritas, poderes, rituais, itens,
                prestigio, recursos, condicoes, 0);
    }

    public Treino treinoEm(Pericia pericia) {
        return treinos.getOrDefault(pericia, Treino.DESTREINADO);
    }

    public boolean temPoder(String codigo) {
        return poderes.stream().anyMatch(p -> p.codigo().equals(codigo));
    }

    /** Em quantos passos a pessoa transcendeu: neles a Sanidade não subiu. */
    public int vezesQueTranscendeu() {
        return (int) poderes.stream().filter(p -> p.codigo().equals(Poder.TRANSCENDER)).count();
    }

    public Agente comRecursos(Recursos novos) {
        return new Agente(conceito, classe, passo, atributos, origem, trilha, trilhaVersatil, treinos, peritas, poderes,
                rituais, itens, prestigio, novos, condicoes, nexLiberado);
    }

    public Agente comCondicoes(Set<Condicao> novas) {
        return new Agente(conceito, classe, passo, atributos, origem, trilha, trilhaVersatil, treinos, peritas, poderes,
                rituais, itens, prestigio, recursos, novas, nexLiberado);
    }

    public Agente comItens(List<ItemNaMochila> novos) {
        return new Agente(conceito, classe, passo, atributos, origem, trilha, trilhaVersatil, treinos, peritas, poderes,
                rituais, novos, prestigio, recursos, condicoes, nexLiberado);
    }

    public Agente comPrestigio(int novo) {
        return new Agente(conceito, classe, passo, atributos, origem, trilha, trilhaVersatil, treinos, peritas, poderes,
                rituais, itens, novo, recursos, condicoes, nexLiberado);
    }

    /** Até que NEX dá para subir com o que o mestre deu; null se não há nada para escolher. */
    public Integer nexLiberadoAte() {
        return nexLiberado > 0 ? Nex.porcento(passo + nexLiberado) : null;
    }

    public Agente comNexLiberado(int novo) {
        return new Agente(conceito, classe, passo, atributos, origem, trilha, trilhaVersatil, treinos, peritas, poderes,
                rituais, itens, prestigio, recursos, condicoes, Math.max(0, Math.min(Nex.ULTIMO_PASSO - passo, novo)));
    }
}
