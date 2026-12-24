package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.dnd5e.srd.Ferramentas;
import br.com.flyrpg.regras.dnd5e.srd.Idiomas;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;

/**
 * Os idiomas e as ferramentas que uma raça, um antecedente ou uma classe dá.
 *
 * @param idiomas              os que já vêm
 * @param idiomasAEscolher     quantos o jogador escolhe
 * @param opcoesDeFerramenta   de onde escolhe a ferramenta; vazio é qualquer uma
 */
public record Saberes(Set<String> idiomas, int idiomasAEscolher, Set<String> ferramentas, int ferramentasAEscolher,
                      Set<String> opcoesDeFerramenta) {

    public static final Saberes NENHUM = new Saberes(Set.of(), 0, Set.of(), 0, Set.of());

    public Saberes {
        idiomas = idiomas == null ? Set.of() : Set.copyOf(idiomas);
        ferramentas = ferramentas == null ? Set.of() : Set.copyOf(ferramentas);
        opcoesDeFerramenta = opcoesDeFerramenta == null ? Set.of() : Set.copyOf(opcoesDeFerramenta);
    }

    /** O que há de errado; vazio se está certo. Os nomes livres a pessoa escreve na ficha, não aqui. */
    List<String> erros() {
        List<String> erros = new ArrayList<>();
        if (!Idiomas.todos().keySet().containsAll(idiomas)) {
            erros.add("Um dos idiomas não existe");
        }
        if (Stream.concat(ferramentas.stream(), opcoesDeFerramenta.stream()).anyMatch(f -> Ferramentas.porCodigo(f).isEmpty())) {
            erros.add("Uma das ferramentas não existe");
        }
        if (idiomasAEscolher < 0 || idiomasAEscolher > 5 || ferramentasAEscolher < 0 || ferramentasAEscolher > 5) {
            erros.add("Dá para deixar até 5 idiomas e 5 ferramentas à escolha");
        }
        return erros;
    }

    /** "Comum, Élfico, 1 idioma à escolha", para mostrar; vazio se não dá nada. */
    public String escritos() {
        List<String> partes = new ArrayList<>();
        idiomas.stream().map(i -> Idiomas.todos().getOrDefault(i, i)).sorted().forEach(partes::add);
        aEscolher(partes, idiomasAEscolher, "idioma", "idiomas");
        ferramentas.stream().map(f -> Ferramentas.porCodigo(f).map(Ferramentas.Ferramenta::nome).orElse(f)).sorted()
                .forEach(partes::add);
        aEscolher(partes, ferramentasAEscolher, "ferramenta", "ferramentas");
        return String.join(", ", partes);
    }

    private static void aEscolher(List<String> partes, int quantos, String um, String varios) {
        if (quantos > 0) {
            partes.add(quantos + " " + (quantos == 1 ? um : varios) + " à escolha");
        }
    }

    public static Saberes idiomas(int aEscolher, String... idiomas) {
        return new Saberes(Set.of(idiomas), aEscolher, Set.of(), 0, Set.of());
    }

    public static Saberes ferramentas(String... ferramentas) {
        return new Saberes(Set.of(), 0, Set.of(ferramentas), 0, Set.of());
    }

    public static Saberes aEscolher(int quantas, Set<String> opcoes) {
        return new Saberes(Set.of(), 0, Set.of(), quantas, opcoes);
    }
}
