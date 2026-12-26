package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.dnd5e.Caracteristica.Usos;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * O passado do personagem. Dá perícias fixas, e às vezes idiomas ou ferramentas.
 *
 * @param descricao a história e o que ele faz, em texto; aparece nas características
 * @param usos      quantas vezes dá para usar por descanso, ou null
 * @param ativavel  os efeitos só valem depois de usar, enquanto durar
 */
public record Antecedente(String codigo, String nome, Set<Pericia> pericias, Saberes saberes, String descricao,
                          Usos usos, boolean ativavel) {

    public static final int MAXIMO_DE_PERICIAS = 4;

    public Antecedente {
        pericias = pericias == null ? Set.of() : Set.copyOf(pericias);
        saberes = saberes == null ? Saberes.NENHUM : saberes;
        descricao = descricao == null ? "" : descricao.strip();
    }

    public Antecedente(String codigo, String nome, Set<Pericia> pericias, Saberes saberes) {
        this(codigo, nome, pericias, saberes, "", null, false);
    }

    /** O texto, os efeitos e os usos dele, pelo mesmo caminho das características da classe. */
    public Optional<Caracteristica> caracteristica(List<Efeito> efeitos) {
        return Caracteristica.solta(codigo, nome, descricao, efeitos, usos, ativavel);
    }

    /** O que há de errado; vazio se está certo. */
    public List<String> erros() {
        List<String> erros = new ArrayList<>(Caracteristica.errosDaSolta(descricao, usos, ativavel));
        if (pericias.size() > MAXIMO_DE_PERICIAS) {
            erros.add("O antecedente dá até " + MAXIMO_DE_PERICIAS + " perícias");
        }
        erros.addAll(saberes.erros());
        return erros;
    }
}
