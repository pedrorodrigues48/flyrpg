package br.com.flyrpg.regras.op;

import br.com.flyrpg.op.CatalogoPronto;
import br.com.flyrpg.regras.op.Agente.ItemNaMochila;
import br.com.flyrpg.regras.op.Agente.PoderEscolhido;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Monta um agente de teste só com o que o teste precisa dizer. */
final class UmAgente {

    static final Livro LIVRO = CatalogoPronto.UNICO;

    private Classe classe = Classe.COMBATENTE;
    private int passo = 1;
    private Atributos atributos = new Atributos(2, 3, 1, 1, 2);
    private String origem = "academico";
    private String trilha;
    private String trilhaVersatil;
    private final Map<Pericia, Treino> treinos = new EnumMap<>(Pericia.class);
    private final List<PoderEscolhido> poderes = new ArrayList<>();
    private final List<ItemNaMochila> itens = new ArrayList<>();
    private final Set<Condicao> condicoes = new HashSet<>();

    static UmAgente de(Classe classe) {
        UmAgente a = new UmAgente();
        a.classe = classe;
        return a;
    }

    UmAgente nex(int porcento) {
        passo = Nex.passo(porcento);
        return this;
    }

    UmAgente atributos(int agilidade, int forca, int intelecto, int presenca, int vigor) {
        atributos = new Atributos(agilidade, forca, intelecto, presenca, vigor);
        return this;
    }

    UmAgente origem(String codigo) {
        origem = codigo;
        return this;
    }

    UmAgente trilha(String codigo) {
        trilha = codigo;
        return this;
    }

    UmAgente versatil(String codigo) {
        trilhaVersatil = codigo;
        return this;
    }

    UmAgente treino(Treino treino, Pericia... pericias) {
        for (Pericia p : pericias) {
            treinos.put(p, treino);
        }
        return this;
    }

    UmAgente poder(String... codigos) {
        for (String c : codigos) {
            poderes.add(new PoderEscolhido(c, passo, null));
        }
        return this;
    }

    UmAgente condicao(Condicao... quais) {
        condicoes.addAll(List.of(quais));
        return this;
    }

    UmAgente usando(String codigo) {
        return usando(codigo, null);
    }

    UmAgente usando(String codigo, Pericia pericia) {
        return item(codigo, 1, true, pericia);
    }

    UmAgente levando(String codigo, int quantos) {
        return item(codigo, quantos, false, null);
    }

    private UmAgente item(String codigo, int quantos, boolean emUso, Pericia pericia) {
        var arma = LIVRO.arma(codigo);
        String nome = arma.map(ArmaDoAgente::nome).orElseGet(() -> LIVRO.item(codigo).orElseThrow().nome());
        int espacos = arma.map(ArmaDoAgente::espacos).orElseGet(() -> LIVRO.item(codigo).orElseThrow().espacos());
        int categoria = arma.map(ArmaDoAgente::categoria).orElseGet(() -> LIVRO.item(codigo).orElseThrow().categoria());
        itens.add(new ItemNaMochila("i" + itens.size(), codigo, nome, quantos, espacos, categoria, emUso, pericia, null));
        return this;
    }

    Agente pronto() {
        Agente sem = new Agente("Teste", classe, passo, atributos, origem, trilha, trilhaVersatil, treinos, Set.of(),
                poderes, List.of(), itens, 0, null, condicoes);
        return sem.comRecursos(Recursos.cheios(CalculadoraDoAgente.calcular(sem, LIVRO).maximos()));
    }

    FichaDoAgente ficha() {
        return CalculadoraDoAgente.calcular(pronto(), LIVRO);
    }
}
