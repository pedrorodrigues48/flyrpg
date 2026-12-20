package br.com.flyrpg.regras.dnd5e;

import java.util.Set;

/**
 * Tudo o que a ficha precisa saber pra fazer as contas.
 * Só guarda escolhas e estado; nada aqui é calculado.
 *
 * @param especialidades perícias com especialização (proficiência em dobro). Precisam estar em {@code pericias}.
 * @param armadura       a armadura de corpo vestida, ou null
 * @param escudo         se está com escudo
 */
public record DadosDaFicha(Raca raca, Classe classe, int nivel, Atributos atributos,
                           Set<Pericia> pericias, Set<Pericia> especialidades,
                           Set<Atributo> salvaguardas, int pvBase,
                           Armadura armadura, boolean escudo) {

    public DadosDaFicha {
        Proficiencia.bonusPorNivel(nivel); // recusa nível fora de 1 a 20
        pericias = Set.copyOf(pericias);
        especialidades = especialidades == null ? Set.of() : Set.copyOf(especialidades);
        salvaguardas = Set.copyOf(salvaguardas);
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

    /** A ficha de um personagem recém-criado: sem armadura, sem especialização. */
    public static DadosDaFicha de(PersonagemCriado criado) {
        return new DadosDaFicha(criado.raca(), criado.classe(), criado.nivel(), criado.atributos(),
                criado.pericias(), Set.of(), criado.salvaguardas(), criado.pvBase(), null, false);
    }

    /** O mesmo personagem com outro nível, atributos e PV base (usado ao subir de nível). */
    public DadosDaFicha noNivel(int novoNivel, Atributos novosAtributos, int novoPvBase) {
        return new DadosDaFicha(raca, classe, novoNivel, novosAtributos, pericias, especialidades,
                salvaguardas, novoPvBase, armadura, escudo);
    }

    public DadosDaFicha vestindo(Armadura novaArmadura, boolean comEscudo) {
        return new DadosDaFicha(raca, classe, nivel, atributos, pericias, especialidades,
                salvaguardas, pvBase, novaArmadura, comEscudo);
    }
}
