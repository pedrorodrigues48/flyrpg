package br.com.flyrpg.regras.dnd5e;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Tudo o que a ficha precisa saber pra fazer as contas.
 * Só guarda escolhas e estado; nada aqui é calculado.
 *
 * @param classes        pelo menos uma; a primeira é a que ele tinha ao ser criado
 * @param especialidades perícias com especialização (proficiência em dobro). Precisam estar em {@code pericias}.
 *                       {@code pericias} e {@code salvaguardas} são as escolhidas e as da classe; ver {@link #proficiente(Pericia)}
 * @param armadura       a armadura de corpo vestida, ou null
 * @param escudo         se está com escudo
 * @param efeitos        o que os itens em uso e as características somam ou trocam. {@code atributos} são os valores sem eles
 */
public record DadosDaFicha(Raca raca, List<NivelDeClasse> classes, Atributos atributos,
                           Set<Pericia> pericias, Set<Pericia> especialidades,
                           Set<Atributo> salvaguardas, int pvBase,
                           Armadura armadura, boolean escudo, List<Efeito> efeitos) {

    private static final int TETO_DOS_LENDARIOS = 24;

    public DadosDaFicha {
        classes = List.copyOf(classes);
        int nivel = nivelTotal(classes);
        Proficiencia.bonusPorNivel(nivel); // recusa nível fora de 1 a 20
        pericias = Set.copyOf(pericias);
        especialidades = especialidades == null ? Set.of() : Set.copyOf(especialidades);
        salvaguardas = Set.copyOf(salvaguardas);
        efeitos = List.copyOf(efeitos);
        Set<Pericia> comProficiencia = proficientes(pericias, efeitos);
        if (!comProficiencia.containsAll(especialidades)) {
            throw new IllegalArgumentException("Especialização só em perícia que já tem proficiência");
        }
        if (armadura != null && armadura.tipo() == TipoDeArmadura.ESCUDO) {
            throw new IllegalArgumentException("O escudo vai no campo escudo, não em armadura");
        }
        if (pvBase < nivel) {
            throw new IllegalArgumentException("PV base não pode ser menor que o nível");
        }
    }

    /** Sem nenhum efeito. */
    public DadosDaFicha(Raca raca, Classe classe, int nivel, Atributos atributos, Set<Pericia> pericias,
                        Set<Pericia> especialidades, Set<Atributo> salvaguardas, int pvBase, Armadura armadura,
                        boolean escudo) {
        this(raca, classe, nivel, atributos, pericias, especialidades, salvaguardas, pvBase, armadura, escudo, List.of());
    }

    /** De uma classe só. */
    public DadosDaFicha(Raca raca, Classe classe, int nivel, Atributos atributos, Set<Pericia> pericias,
                        Set<Pericia> especialidades, Set<Atributo> salvaguardas, int pvBase, Armadura armadura,
                        boolean escudo, List<Efeito> efeitos) {
        this(raca, List.of(new NivelDeClasse(classe, nivel)), atributos, pericias, especialidades, salvaguardas, pvBase,
                armadura, escudo, efeitos);
    }

    private static int nivelTotal(List<NivelDeClasse> classes) {
        return classes.stream().mapToInt(NivelDeClasse::nivel).sum();
    }

    /** O nível do personagem: a soma das classes. */
    public int nivel() {
        return nivelTotal(classes);
    }

    /** A classe com que ele começou. */
    public Classe classe() {
        return classes.getFirst().classe();
    }

    /** O nível nesta classe; 0 se não tem. */
    public int nivelEm(String codigoDaClasse) {
        return classes.stream().filter(c -> c.ehDe(codigoDaClasse)).mapToInt(NivelDeClasse::nivel).sum();
    }

    /** Com o que ele ganhou das classes. A especialização em uma perícia que ele perdeu (tirou o item) fica de fora. */
    public DadosDaFicha com(CaracteristicasDoPersonagem caracteristicas) {
        List<Efeito> todos = new ArrayList<>(efeitos);
        todos.addAll(caracteristicas.efeitos(armadura, escudo));
        Set<Pericia> dobradas = new HashSet<>(especialidades);
        dobradas.addAll(caracteristicas.especialidades());
        dobradas.retainAll(proficientes(pericias, todos));
        return new DadosDaFicha(raca, classes, atributos, pericias, dobradas, salvaguardas, pvBase, armadura,
                escudo, todos);
    }

    /** A ficha de um personagem recém-criado: sem armadura, sem especialização. */
    public static DadosDaFicha de(PersonagemCriado criado) {
        return new DadosDaFicha(criado.raca(), criado.classe(), criado.nivel(), criado.atributos(),
                criado.pericias(), Set.of(), criado.salvaguardas(), criado.pvBase(), null, false);
    }

    /** O mesmo personagem depois de subir de nível. */
    public DadosDaFicha com(List<NivelDeClasse> novasClasses, Atributos novosAtributos, Set<Pericia> novasPericias,
                            int novoPvBase) {
        return new DadosDaFicha(raca, novasClasses, novosAtributos, novasPericias, especialidades,
                salvaguardas, novoPvBase, armadura, escudo, efeitos);
    }

    public DadosDaFicha vestindo(Armadura novaArmadura, boolean comEscudo) {
        return new DadosDaFicha(raca, classes, atributos, pericias, especialidades,
                salvaguardas, pvBase, novaArmadura, comEscudo, efeitos);
    }

    public DadosDaFicha vestindo(Equipamento.Vestido vestido) {
        return new DadosDaFicha(raca, classes, atributos, pericias, especialidades,
                salvaguardas, pvBase, vestido.armadura(), vestido.escudo(), vestido.efeitos());
    }

    /**
     * Os atributos com os efeitos: os bônus somam até 20, e o item que "passa a FOR para 19" só conta se ela for menor.
     */
    public Atributos atributosComEfeitos() {
        Atributos total = atributos;
        for (Atributo atributo : Atributo.values()) {
            int base = atributos.valor(atributo);
            int somado = base + soma(TipoDeEfeito.ATRIBUTO, atributo);
            int valor = somado > base ? Math.max(base, Math.min(AumentoDeAtributo.TETO, somado))
                    : Math.max(Modificadores.VALOR_MINIMO, somado);
            for (Efeito efeito : efeitos) {
                if (efeito.tipo() == TipoDeEfeito.ATRIBUTO_MINIMO && atributo.name().equals(efeito.alvo())) {
                    valor = Math.max(valor, efeito.valor());
                }
            }
            int ate24 = soma(TipoDeEfeito.ATRIBUTO_ATE_24, atributo);
            if (ate24 > 0) {
                valor = Math.max(valor, Math.min(TETO_DOS_LENDARIOS, valor + ate24));
            }
            total = total.com(atributo, valor);
        }
        return total;
    }

    public Set<Pericia> proficiencias() {
        return proficientes(pericias, efeitos);
    }

    public boolean proficiente(Pericia pericia) {
        return proficiencias().contains(pericia);
    }

    public boolean proficiente(Atributo salvaguarda) {
        return salvaguardas.contains(salvaguarda) || efeitos.stream()
                .anyMatch(e -> e.tipo() == TipoDeEfeito.PROFICIENCIA_EM_SALVAGUARDA
                        && (e.alvo() == null || e.alvo().equals(salvaguarda.name())));
    }

    private static Set<Pericia> proficientes(Set<Pericia> escolhidas, List<Efeito> efeitos) {
        Set<Pericia> todas = new HashSet<>(escolhidas);
        efeitos.stream().filter(e -> e.tipo() == TipoDeEfeito.PROFICIENCIA_EM_PERICIA)
                .forEach(e -> todas.add(Pericia.valueOf(e.alvo())));
        return todas;
    }

    /** O que entra num teste deste atributo quando a proficiência não entra. Duas fontes não se somam: vale a maior. */
    int meiaProficiencia(Atributo atributo) {
        int proficiencia = bonusDeProficiencia();
        return efeitos.stream().filter(e -> e.tipo() == TipoDeEfeito.MEIA_PROFICIENCIA)
                .filter(e -> e.alvo() == null || e.alvo().equals(atributo.name()))
                .mapToInt(e -> e.alvo() == null ? proficiencia / 2 : (proficiencia + 1) / 2).max().orElse(0);
    }

    public int bonusDeProficiencia() {
        return Proficiencia.bonusPorNivel(nivel()) + soma(TipoDeEfeito.PROFICIENCIA, null);
    }

    /** A soma dos efeitos de um tipo que não têm alvo ou que têm este. */
    int soma(TipoDeEfeito tipo, Enum<?> alvo) {
        return efeitos.stream().filter(e -> e.tipo() == tipo)
                .filter(e -> e.alvo() == null || (alvo != null && alvo.name().equals(e.alvo())))
                .mapToInt(Efeito::valor).sum();
    }
}
