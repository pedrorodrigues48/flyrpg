package br.com.flyrpg.regras.dnd5e.srd;

import br.com.flyrpg.regras.dnd5e.Saberes;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/** As ferramentas do SRD 5.1, com os mesmos códigos dos itens, e as que cada classe dá. */
public final class Ferramentas {

    public enum Grupo {
        ARTESAO("Ferramentas de artesão"), INSTRUMENTO("Instrumentos musicais"), JOGO("Jogos"), OUTRA("Outras");

        private final String nome;

        Grupo(String nome) {
            this.nome = nome;
        }

        public String nome() {
            return nome;
        }
    }

    public record Ferramenta(String codigo, String nome, Grupo grupo) {
    }

    private static final List<Ferramenta> TODAS = List.of(
            new Ferramenta("ferramentas-de-carpinteiro", "Ferramentas de carpinteiro", Grupo.ARTESAO),
            new Ferramenta("ferramentas-de-cartografo", "Ferramentas de cartógrafo", Grupo.ARTESAO),
            new Ferramenta("ferramentas-de-coureiro", "Ferramentas de coureiro", Grupo.ARTESAO),
            new Ferramenta("ferramentas-de-entalhador", "Ferramentas de entalhador", Grupo.ARTESAO),
            new Ferramenta("ferramentas-de-ferreiro", "Ferramentas de ferreiro", Grupo.ARTESAO),
            new Ferramenta("ferramentas-de-funileiro", "Ferramentas de funileiro", Grupo.ARTESAO),
            new Ferramenta("ferramentas-de-joalheiro", "Ferramentas de joalheiro", Grupo.ARTESAO),
            new Ferramenta("ferramentas-de-oleiro", "Ferramentas de oleiro", Grupo.ARTESAO),
            new Ferramenta("ferramentas-de-pedreiro", "Ferramentas de pedreiro", Grupo.ARTESAO),
            new Ferramenta("ferramentas-de-sapateiro", "Ferramentas de sapateiro", Grupo.ARTESAO),
            new Ferramenta("ferramentas-de-tecelao", "Ferramentas de tecelão", Grupo.ARTESAO),
            new Ferramenta("ferramentas-de-vidreiro", "Ferramentas de vidreiro", Grupo.ARTESAO),
            new Ferramenta("suprimentos-de-alquimista", "Suprimentos de alquimista", Grupo.ARTESAO),
            new Ferramenta("suprimentos-de-caligrafo", "Suprimentos de calígrafo", Grupo.ARTESAO),
            new Ferramenta("suprimentos-de-cervejeiro", "Suprimentos de cervejeiro", Grupo.ARTESAO),
            new Ferramenta("suprimentos-de-pintor", "Suprimentos de pintor", Grupo.ARTESAO),
            new Ferramenta("utensilios-de-cozinheiro", "Utensílios de cozinheiro", Grupo.ARTESAO),
            new Ferramenta("alaude", "Alaúde", Grupo.INSTRUMENTO),
            new Ferramenta("charamela", "Charamela", Grupo.INSTRUMENTO),
            new Ferramenta("flauta", "Flauta", Grupo.INSTRUMENTO),
            new Ferramenta("flauta-de-pa", "Flauta de Pã", Grupo.INSTRUMENTO),
            new Ferramenta("gaita-de-foles", "Gaita de foles", Grupo.INSTRUMENTO),
            new Ferramenta("lira", "Lira", Grupo.INSTRUMENTO),
            new Ferramenta("salterio", "Saltério", Grupo.INSTRUMENTO),
            new Ferramenta("tambor", "Tambor", Grupo.INSTRUMENTO),
            new Ferramenta("trompa", "Trompa", Grupo.INSTRUMENTO),
            new Ferramenta("viola", "Viola", Grupo.INSTRUMENTO),
            new Ferramenta("baralho", "Baralho", Grupo.JOGO),
            new Ferramenta("conjunto-de-dados", "Conjunto de dados", Grupo.JOGO),
            new Ferramenta("ferramentas-de-ladrao", "Ferramentas de ladrão", Grupo.OUTRA),
            new Ferramenta("ferramentas-de-navegacao", "Ferramentas de navegação", Grupo.OUTRA),
            new Ferramenta("kit-de-disfarce", "Kit de disfarce", Grupo.OUTRA),
            new Ferramenta("kit-de-envenenador", "Kit de envenenador", Grupo.OUTRA),
            new Ferramenta("kit-de-falsificacao", "Kit de falsificação", Grupo.OUTRA),
            new Ferramenta("kit-de-herbalismo", "Kit de herbalismo", Grupo.OUTRA));

    private static final Saberes LADRAO = Saberes.ferramentas("ferramentas-de-ladrao");

    private static final Map<String, Saberes> DA_CLASSE = Map.of(
            "bardo", Saberes.aEscolher(3, dosGrupos(Grupo.INSTRUMENTO)),
            "druida", Saberes.ferramentas("kit-de-herbalismo"),
            "ladino", LADRAO,
            "monge", Saberes.aEscolher(1, dosGrupos(Grupo.ARTESAO, Grupo.INSTRUMENTO)));

    /** Quem entra na classe depois de ter outra ganha menos. */
    private static final Map<String, Saberes> DE_MULTICLASSE = Map.of(
            "bardo", Saberes.aEscolher(1, dosGrupos(Grupo.INSTRUMENTO)),
            "ladino", LADRAO);

    private Ferramentas() {
    }

    public static List<Ferramenta> todas() {
        return TODAS;
    }

    public static Optional<Ferramenta> porCodigo(String codigo) {
        return TODAS.stream().filter(f -> f.codigo().equals(codigo)).findFirst();
    }

    public static Saberes daClasse(String classe) {
        return DA_CLASSE.getOrDefault(classe, Saberes.NENHUM);
    }

    public static Saberes deMulticlasse(String classe) {
        return DE_MULTICLASSE.getOrDefault(classe, Saberes.NENHUM);
    }

    private static Set<String> dosGrupos(Grupo... grupos) {
        return TODAS.stream().filter(f -> Arrays.asList(grupos).contains(f.grupo())).map(Ferramenta::codigo)
                .collect(Collectors.toUnmodifiableSet());
    }
}
