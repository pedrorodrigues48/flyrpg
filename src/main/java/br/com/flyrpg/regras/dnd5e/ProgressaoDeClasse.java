package br.com.flyrpg.regras.dnd5e;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * O que uma classe ganha em cada nível, do 1 ao 20.
 * Só os nomes; o texto e o efeito de cada uma ficam no {@link GuiaDaClasse}.
 *
 * @param caracteristicas         nível → características novas naquele nível (sem o aumento de atributo)
 * @param niveisDeAumentoDeAtributo níveis em que a classe dá Aumento de Valor de Atributo
 */
public record ProgressaoDeClasse(String codigoDaClasse,
                                 Map<Integer, List<String>> caracteristicas,
                                 Set<Integer> niveisDeAumentoDeAtributo) {

    public static final String AUMENTO = "Aumento de Valor de Atributo";

    private static final String DA_SUBCLASSE = "Característica d";

    /** Os níveis em que quase todas as classes dão aumento de atributo. */
    public static final Set<Integer> AUMENTOS_PADRAO = Set.of(4, 8, 12, 16, 19);

    public ProgressaoDeClasse {
        Map<Integer, List<String>> copia = new TreeMap<>();
        caracteristicas.forEach((nivel, nomes) -> {
            conferirNivel(nivel);
            copia.put(nivel, List.copyOf(nomes));
        });
        caracteristicas = Map.copyOf(copia);
        niveisDeAumentoDeAtributo.forEach(ProgressaoDeClasse::conferirNivel);
        niveisDeAumentoDeAtributo = Set.copyOf(niveisDeAumentoDeAtributo);
    }

    public boolean daAumentoNo(int nivel) {
        conferirNivel(nivel);
        return niveisDeAumentoDeAtributo.contains(nivel);
    }

    /** Tudo o que o personagem ganha ao chegar nesse nível, já com o aumento de atributo se tiver. */
    public List<String> ganhosNo(int nivel) {
        conferirNivel(nivel);
        List<String> ganhos = new ArrayList<>(caracteristicas.getOrDefault(nivel, List.of()));
        if (niveisDeAumentoDeAtributo.contains(nivel)) {
            ganhos.add(AUMENTO);
        }
        return List.copyOf(ganhos);
    }

    /** Com a subclasse escolhida, o nome de cada característica dela entra no lugar do "Característica do...". */
    public List<String> ganhosNo(int nivel, Subclasse subclasse) {
        if (subclasse == null) {
            return ganhosNo(nivel);
        }
        List<String> ganhos = new ArrayList<>(ganhosNo(nivel).stream().filter(g -> !g.startsWith(DA_SUBCLASSE)).toList());
        subclasse.caracteristicas().stream().filter(c -> c.nivel() == nivel).map(Caracteristica::nome).forEach(ganhos::add);
        return List.copyOf(ganhos);
    }

    private static void conferirNivel(int nivel) {
        if (nivel < 1 || nivel > Experiencia.NIVEL_MAXIMO) {
            throw new IllegalArgumentException("Nível precisa estar entre 1 e " + Experiencia.NIVEL_MAXIMO + ", veio " + nivel);
        }
    }
}
