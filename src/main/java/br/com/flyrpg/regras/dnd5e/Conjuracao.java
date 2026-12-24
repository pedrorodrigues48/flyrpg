package br.com.flyrpg.regras.dnd5e;

import java.util.List;

/**
 * Como uma classe conjura magias.
 *
 * @param atributo        o atributo de conjuração (Mago: INT, Clérigo: SAB, Bardo: CAR)
 * @param prepara         true: escolhe as preparadas a cada descanso longo (Clérigo, Druida, Mago, Paladino).
 *                        false: conhece uma lista fixa que só muda ao subir de nível (Bardo, Feiticeiro, Bruxo, Patrulheiro).
 * @param conjuraRituais  pode conjurar magias de ritual sem gastar espaço
 * @param truques         quantos truques sabe, do nível 1 ao 20
 * @param conhecidas      quantas magias conhece, do nível 1 ao 20 (vazia pra quem prepara)
 */
public record Conjuracao(String codigoDaClasse, TipoDeConjurador tipo, Atributo atributo,
                         boolean prepara, boolean conjuraRituais,
                         List<Integer> truques, List<Integer> conhecidas) {

    public Conjuracao {
        truques = List.copyOf(truques);
        conhecidas = List.copyOf(conhecidas);
        if (truques.size() != Experiencia.NIVEL_MAXIMO) {
            throw new IllegalArgumentException("Tabela de truques precisa ter 20 níveis: " + codigoDaClasse);
        }
        if (prepara != conhecidas.isEmpty()) {
            throw new IllegalArgumentException("Quem prepara não tem tabela de conhecidas, e vice-versa: " + codigoDaClasse);
        }
        if (!prepara && conhecidas.size() != Experiencia.NIVEL_MAXIMO) {
            throw new IllegalArgumentException("Tabela de conhecidas precisa ter 20 níveis: " + codigoDaClasse);
        }
    }

    /** CD pra resistir às magias: 8 + proficiência + modificador do atributo. */
    public int cd(int nivel, Atributos atributos) {
        return 8 + bonusDeAtaque(nivel, atributos);
    }

    /** A CD de quem tem esta ficha, já com os itens em uso. */
    public int cd(Ficha ficha) {
        return 8 + ficha.bonusDeProficiencia() + ficha.modificador(atributo) + ficha.bonusNaCdDeMagia();
    }

    public int bonusDeAtaque(Ficha ficha) {
        return ficha.bonusDeProficiencia() + ficha.modificador(atributo) + ficha.bonusNoAtaqueDeMagia();
    }

    /** Bônus de ataque com magia: proficiência + modificador do atributo. */
    public int bonusDeAtaque(int nivel, Atributos atributos) {
        return Proficiencia.bonusPorNivel(nivel) + atributos.modificador(atributo);
    }

    public int truquesNo(int nivel) {
        return truques.get(indice(nivel));
    }

    /**
     * Quantas magias (sem contar truques) o personagem pode ter preparadas ou conhecidas.
     * Quem prepara: modificador + nível (meio-conjurador: metade do nível), no mínimo 1.
     */
    public int limiteDeMagias(int nivel, Atributos atributos) {
        int indice = indice(nivel);
        if (!prepara) {
            return conhecidas.get(indice);
        }
        if (Espacos.cheios(tipo, nivel).circuloMaisAlto() == 0) {
            return 0; // Paladino no nível 1 ainda não conjura
        }
        int nivelQueConta = tipo == TipoDeConjurador.MEIO ? nivel / 2 : nivel;
        return Math.max(1, atributos.modificador(atributo) + nivelQueConta);
    }

    /** Os espaços cheios desse nível. */
    public Espacos espacosNo(int nivel) {
        return Espacos.cheios(tipo, nivel);
    }

    private static int indice(int nivel) {
        Proficiencia.bonusPorNivel(nivel); // recusa nível fora de 1 a 20
        return nivel - 1;
    }
}
