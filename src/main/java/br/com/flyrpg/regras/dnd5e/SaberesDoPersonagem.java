package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.dnd5e.srd.Ferramentas;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Os idiomas e as ferramentas: o que a raça, o antecedente e as classes dão, mais o que a pessoa escolheu.
 *
 * @param idiomasDados     código → de onde veio
 * @param ferramentasDadas código → de onde veio
 * @param sugeridas        as ferramentas entre as quais ele tem de escolher
 */
public record SaberesDoPersonagem(Map<String, String> idiomasDados, int idiomasAEscolher,
                                  Map<String, String> ferramentasDadas, int ferramentasAEscolher, Set<String> sugeridas,
                                  Set<String> idiomasEscolhidos, Set<String> ferramentasEscolhidas) {

    public static final int MAXIMO_DE_LETRAS = 40;

    private record Fonte(String nome, Saberes saberes) {
    }

    public static SaberesDoPersonagem de(Raca raca, Antecedente antecedente, List<NivelDeClasse> classes,
                                         Set<String> idiomas, Set<String> ferramentas) {
        List<Fonte> fontes = new ArrayList<>();
        fontes.add(new Fonte(raca.nome(), raca.saberes()));
        fontes.add(new Fonte(antecedente.nome(), antecedente.saberes()));
        for (int i = 0; i < classes.size(); i++) {
            Classe classe = classes.get(i).classe();
            fontes.add(new Fonte(classe.nome(), i == 0 ? Ferramentas.daClasse(classe.codigo())
                    : Ferramentas.deMulticlasse(classe.codigo())));
        }
        Map<String, String> idiomasDados = new LinkedHashMap<>();
        Map<String, String> ferramentasDadas = new LinkedHashMap<>();
        Set<String> sugeridas = new HashSet<>();
        int idiomasAEscolher = 0;
        int ferramentasAEscolher = 0;
        for (Fonte f : fontes) {
            f.saberes().idiomas().stream().sorted().forEach(i -> idiomasDados.putIfAbsent(i, f.nome()));
            f.saberes().ferramentas().stream().sorted().forEach(i -> ferramentasDadas.putIfAbsent(i, f.nome()));
            sugeridas.addAll(f.saberes().opcoesDeFerramenta());
            idiomasAEscolher += f.saberes().idiomasAEscolher();
            ferramentasAEscolher += f.saberes().ferramentasAEscolher();
        }
        return new SaberesDoPersonagem(idiomasDados, idiomasAEscolher, ferramentasDadas, ferramentasAEscolher, sugeridas,
                semOsDados(idiomas, idiomasDados), semOsDados(ferramentas, ferramentasDadas));
    }

    private static Set<String> semOsDados(Set<String> escolhidos, Map<String, String> dados) {
        Set<String> resto = new HashSet<>(escolhidos);
        resto.removeAll(dados.keySet());
        return Set.copyOf(resto);
    }

    public int idiomasFaltando() {
        return Math.max(0, idiomasAEscolher - idiomasEscolhidos.size());
    }

    public int ferramentasFaltando() {
        return Math.max(0, ferramentasAEscolher - ferramentasEscolhidas.size());
    }

    /** O bônus de um teste com a ferramenta: o do atributo mais a proficiência, em dobro com especialização. */
    public static int bonusDoTeste(Ficha ficha, Atributo atributo, boolean especialista) {
        return ficha.modificador(atributo) + ficha.bonusDeProficiencia() * (especialista ? 2 : 1);
    }

    /** O que há de errado nos nomes escritos à mão; vazio se está certo. */
    public static List<String> erros(Set<String> escritos) {
        return escritos.stream().anyMatch(e -> e == null || e.isBlank() || e.length() > MAXIMO_DE_LETRAS)
                ? List.of("Cada idioma ou ferramenta vai de 1 a " + MAXIMO_DE_LETRAS + " letras") : List.of();
    }
}
