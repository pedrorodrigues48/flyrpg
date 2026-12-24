package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.dnd5e.srd.Classes;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Uma subclasse, do SRD ou criada por alguém.
 *
 * @param classe    o código da classe
 * @param magias    nível → as magias que ela dá
 * @param soNaLista as magias só entram na lista de onde se escolhe (Patrono do bruxo); senão, ficam sempre preparadas
 */
public record Subclasse(String codigo, String nome, String classe, String descricao, List<Caracteristica> caracteristicas,
                        Map<Integer, List<String>> magias, boolean soNaLista) {

    private static final int MAXIMO_DE_CARACTERISTICAS = 30;

    /** Preenche os códigos que faltam: é por eles que a ficha guarda os usos e as escolhas. */
    public Subclasse {
        descricao = descricao == null ? "" : descricao.strip();
        caracteristicas = comCodigos(caracteristicas == null ? List.of() : caracteristicas);
        magias = magias == null ? Map.of() : Map.copyOf(magias);
    }

    public List<String> erros() {
        List<String> erros = new ArrayList<>();
        if (Classes.porCodigo(classe).isEmpty()) {
            erros.add("Escolha a classe");
        }
        if (descricao.length() > Caracteristica.MAXIMO_DE_LETRAS) {
            erros.add("A descrição pode ter até 10 mil letras");
        }
        if (caracteristicas.isEmpty()) {
            erros.add("A subclasse precisa de pelo menos uma característica");
        }
        if (caracteristicas.size() > MAXIMO_DE_CARACTERISTICAS) {
            erros.add("A subclasse pode ter até " + MAXIMO_DE_CARACTERISTICAS + " características");
        }
        caracteristicas.forEach(c -> erros.addAll(c.erros()));
        return erros;
    }

    private static List<Caracteristica> comCodigos(List<Caracteristica> lista) {
        Set<String> usados = new HashSet<>();
        List<Caracteristica> prontas = new ArrayList<>();
        for (Caracteristica c : lista) {
            if (c != null && c.codigo() != null && !c.codigo().isBlank()) {
                usados.add(c.codigo());
            }
        }
        Set<String> vistos = new HashSet<>();
        for (Caracteristica c : lista) {
            if (c == null) {
                continue;
            }
            boolean tem = c.codigo() != null && !c.codigo().isBlank() && vistos.add(c.codigo());
            String codigo = c.codigo();
            if (!tem) {
                String base = CodigoProprio.de(c.nome() == null || c.nome().isBlank() ? "caracteristica" : c.nome());
                codigo = base;
                for (int i = 2; !usados.add(codigo) || vistos.contains(codigo); i++) {
                    codigo = base + "-" + i;
                }
                vistos.add(codigo);
            }
            prontas.add(new Caracteristica(codigo, c.nome(), c.nivel(), c.descricao(), c.exige(), c.efeitos(), c.condicao(),
                    c.usos(), c.ativavel(), c.danoExtra(), c.magias(), c.aVontade(), c.escolha()));
        }
        return List.copyOf(prontas);
    }
}
