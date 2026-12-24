package br.com.flyrpg.regras.dnd5e;

import java.util.List;
import java.util.Set;

/**
 * Tudo o que a ficha precisa saber pra fazer as contas.
 * Só guarda escolhas e estado; nada aqui é calculado.
 *
 * @param especialidades perícias com especialização (proficiência em dobro). Precisam estar em {@code pericias}.
 * @param armadura       a armadura de corpo vestida, ou null
 * @param escudo         se está com escudo
 * @param efeitos        o que os itens em uso somam ou trocam. {@code atributos} são os valores sem eles
 */
public record DadosDaFicha(Raca raca, Classe classe, int nivel, Atributos atributos,
                           Set<Pericia> pericias, Set<Pericia> especialidades,
                           Set<Atributo> salvaguardas, int pvBase,
                           Armadura armadura, boolean escudo, List<Efeito> efeitos) {

    public DadosDaFicha {
        Proficiencia.bonusPorNivel(nivel); // recusa nível fora de 1 a 20
        pericias = Set.copyOf(pericias);
        especialidades = especialidades == null ? Set.of() : Set.copyOf(especialidades);
        salvaguardas = Set.copyOf(salvaguardas);
        efeitos = List.copyOf(efeitos);
        if (!pericias.containsAll(especialidades)) {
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

    /** A ficha de um personagem recém-criado: sem armadura, sem especialização. */
    public static DadosDaFicha de(PersonagemCriado criado) {
        return new DadosDaFicha(criado.raca(), criado.classe(), criado.nivel(), criado.atributos(),
                criado.pericias(), Set.of(), criado.salvaguardas(), criado.pvBase(), null, false);
    }

    /** O mesmo personagem com outro nível, atributos e PV base (usado ao subir de nível). */
    public DadosDaFicha noNivel(int novoNivel, Atributos novosAtributos, int novoPvBase) {
        return new DadosDaFicha(raca, classe, novoNivel, novosAtributos, pericias, especialidades,
                salvaguardas, novoPvBase, armadura, escudo, efeitos);
    }

    public DadosDaFicha vestindo(Armadura novaArmadura, boolean comEscudo) {
        return new DadosDaFicha(raca, classe, nivel, atributos, pericias, especialidades,
                salvaguardas, pvBase, novaArmadura, comEscudo, efeitos);
    }

    public DadosDaFicha vestindo(Equipamento.Vestido vestido) {
        return new DadosDaFicha(raca, classe, nivel, atributos, pericias, especialidades,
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
            total = total.com(atributo, valor);
        }
        return total;
    }

    public int bonusDeProficiencia() {
        return Proficiencia.bonusPorNivel(nivel) + soma(TipoDeEfeito.PROFICIENCIA, null);
    }

    /** A soma dos efeitos de um tipo que não têm alvo ou que têm este. */
    int soma(TipoDeEfeito tipo, Enum<?> alvo) {
        return efeitos.stream().filter(e -> e.tipo() == tipo)
                .filter(e -> e.alvo() == null || (alvo != null && alvo.name().equals(e.alvo())))
                .mapToInt(Efeito::valor).sum();
    }
}
