package br.com.flyrpg.regras.op;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Confere as escolhas da criação e monta o agente de NEX 5%. */
public final class CriacaoDeAgente {

    public static final int RITUAIS_NO_COMECO = 3;

    /**
     * @param pericias         as escolhidas, sem as da origem nem as que a classe dá sem escolha
     * @param poderParanormal  só para a origem que já começa com um
     * @param peritas          as duas do Perito, no especialista
     */
    public record Pedido(String conceito, Atributos atributos, String origem, Classe classe, Set<Pericia> pericias,
                         Set<Pericia> peritas, List<String> rituais, String poderParanormal,
                         List<Agente.ItemNaMochila> itens) {

        public Pedido {
            pericias = pericias == null ? Set.of() : Set.copyOf(pericias);
            peritas = peritas == null ? Set.of() : Set.copyOf(peritas);
            rituais = rituais == null ? List.of() : List.copyOf(rituais);
            itens = itens == null ? List.of() : List.copyOf(itens);
        }
    }

    /**
     * O que já vem e o que falta escolher.
     *
     * @param daOrigem  já treinadas pela origem
     * @param daClasse  já treinadas pela classe, sem escolha
     * @param escolhas  de cada conjunto, uma
     * @param total     quantas perícias marcar, contando as dos conjuntos
     */
    public record Pericias(Set<Pericia> daOrigem, Set<Pericia> daClasse, List<Set<Pericia>> escolhas, int total) {
    }

    private CriacaoDeAgente() {
    }

    /** Uma perícia que a origem e a classe dão ao mesmo tempo vira uma escolha livre a mais. */
    public static Pericias pericias(Classe classe, OrigemDoAgente origem, int intelecto) {
        Set<Pericia> daOrigem = conjunto(origem.pericias());
        Set<Pericia> daClasse = EnumSet.noneOf(Pericia.class);
        List<Set<Pericia>> escolhas = new ArrayList<>();
        for (Set<Pericia> grupo : classe.periciasDaClasse()) {
            if (grupo.size() == 1) {
                daClasse.addAll(grupo);
            } else {
                escolhas.add(conjunto(grupo));
            }
        }
        Set<Pericia> prontas = conjunto(daOrigem);
        prontas.addAll(daClasse);
        int todas = OrigemDoAgente.PERICIAS + classe.periciasDaClasse().size() + classe.periciasLivres(intelecto);
        return new Pericias(daOrigem, daClasse, escolhas, todas - prontas.size());
    }

    public static Agente criar(Pedido pedido, Livro livro) {
        List<String> erros = new ArrayList<>();
        if (pedido.atributos() == null) {
            erros.add("Distribua os atributos");
        } else {
            erros.addAll(pedido.atributos().errosDaCriacao());
        }
        if (pedido.classe() == null) {
            erros.add("Escolha a classe");
        }
        OrigemDoAgente origem = pedido.origem() == null ? null : livro.origem(pedido.origem()).orElse(null);
        if (origem == null) {
            erros.add("Escolha a origem");
        }
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }

        Pericias regras = pericias(pedido.classe(), origem, pedido.atributos().intelecto());
        Set<Pericia> treinadas = conjunto(regras.daOrigem());
        treinadas.addAll(regras.daClasse());
        if (pedido.pericias().stream().anyMatch(treinadas::contains)) {
            erros.add("Você escolheu uma perícia que já tem pela origem ou pela classe");
        }
        treinadas.addAll(pedido.pericias());
        for (Set<Pericia> grupo : regras.escolhas()) {
            if (grupo.stream().noneMatch(treinadas::contains)) {
                erros.add("Escolha " + String.join(" ou ", grupo.stream().map(Pericia::nome).toList()));
            }
        }
        if (pedido.pericias().size() != regras.total()) {
            erros.add("Escolha " + regras.total() + " perícias; você marcou " + pedido.pericias().size());
        }
        erros.addAll(errosDoPerito(pedido.classe(), pedido.peritas(), treinadas));

        List<Agente.PoderEscolhido> poderes = new ArrayList<>();
        if (origem.efeitos().stream().anyMatch(e -> e.tipo() == Efeito.Tipo.SANIDADE_PELA_METADE)) {
            Poder poder = pedido.poderParanormal() == null ? null : livro.poder(pedido.poderParanormal()).orElse(null);
            if (poder == null || poder.tipo() != Poder.Tipo.PARANORMAL) {
                erros.add("Esta origem começa com um poder paranormal: escolha um");
            } else {
                poderes.add(new Agente.PoderEscolhido(poder.codigo(), 1, null));
            }
        }
        int rituais = pedido.classe() == Classe.OCULTISTA ? RITUAIS_NO_COMECO : 0;
        erros.addAll(errosDosRituais(pedido.rituais(), List.of(), rituais, 1, livro));

        Map<Pericia, Treino> treinos = new EnumMap<>(Pericia.class);
        treinadas.forEach(p -> treinos.put(p, Treino.TREINADO));
        Agente agente = new Agente(pedido.conceito(), pedido.classe(), 1, pedido.atributos(), origem.codigo(), null, null,
                treinos, pedido.peritas(), poderes, pedido.rituais(), pedido.itens(), 0, null, Set.of());
        FichaDoAgente ficha = CalculadoraDoAgente.calcular(agente, livro);
        if (ficha.carga().passouDoMaximo()) {
            erros.add("É peso demais: cabem no máximo " + ficha.carga().maximo() + " espaços");
        }
        erros.addAll(errosDaPatente(ficha));
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }
        return agente.comRecursos(Recursos.cheios(ficha.maximos()));
    }

    static List<String> errosDoPerito(Classe classe, Set<Pericia> peritas, Set<Pericia> treinadas) {
        if (classe != Classe.ESPECIALISTA) {
            return peritas.isEmpty() ? List.of() : List.of("Só o especialista escolhe perícias do Perito");
        }
        List<String> erros = new ArrayList<>();
        if (peritas.size() != HabilidadeDaClasse.PERICIAS_DO_PERITO) {
            erros.add("Escolha duas perícias para o Perito");
        }
        if (peritas.contains(Pericia.LUTA) || peritas.contains(Pericia.PONTARIA)) {
            erros.add("O Perito não vale para Luta nem Pontaria");
        }
        if (!treinadas.containsAll(peritas)) {
            erros.add("As perícias do Perito precisam ser treinadas");
        }
        return erros;
    }

    static List<String> errosDosRituais(List<String> novos, List<String> jaTem, int quantos, int circuloMaximo, Livro livro) {
        List<String> erros = new ArrayList<>();
        if (novos.size() != quantos) {
            erros.add(quantos == 0 ? "Este passo não dá ritual" : quantos == 1 ? "Escolha 1 ritual"
                    : "Escolha " + quantos + " rituais");
        }
        if (new LinkedHashSet<>(novos).size() != novos.size() || novos.stream().anyMatch(jaTem::contains)) {
            erros.add("Você já conhece um dos rituais escolhidos");
        }
        for (String codigo : novos) {
            Ritual ritual = livro.ritual(codigo).orElse(null);
            if (ritual == null) {
                erros.add("Ritual desconhecido");
            } else if (ritual.circulo() > circuloMaximo) {
                erros.add(ritual.nome() + " é do " + ritual.circulo() + "º círculo, e o seu máximo é o " + circuloMaximo + "º");
            }
        }
        return erros;
    }

    private static List<String> errosDaPatente(FichaDoAgente ficha) {
        List<String> erros = new ArrayList<>();
        List<String> nomes = List.of("I", "II", "III", "IV");
        for (int i = 0; i < nomes.size(); i++) {
            int limite = ficha.patente().porCategoria().get(i);
            if (ficha.itensPorCategoria().get(i) > limite) {
                erros.add(limite == 0 ? "Como " + ficha.patente().nome().toLowerCase() + ", você não leva item de categoria " + nomes.get(i)
                        : "Como " + ficha.patente().nome().toLowerCase() + ", você leva até " + limite + " itens de categoria " + nomes.get(i));
            }
        }
        return erros;
    }

    private static Set<Pericia> conjunto(Collection<Pericia> pericias) {
        return pericias.isEmpty() ? EnumSet.noneOf(Pericia.class) : EnumSet.copyOf(pericias);
    }
}
