package br.com.flyrpg.regras.dnd5e;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Uma magia: o que as regras de conjuração precisam saber, o que ela rola e o texto para ler na mesa.
 *
 * @param circulo           0 = truque; 1 a 9 = círculo da magia
 * @param concentracao      precisa manter concentração enquanto dura
 * @param ritual            pode ser conjurada como ritual (10 minutos a mais, sem gastar espaço)
 * @param classes           códigos das classes que têm essa magia na lista
 * @param tempo             "1 ação", "1 ação bônus"...
 * @param componentes       "V, S, M"
 * @param emCirculosMaiores o que muda com um espaço maior, ou null
 * @param ataque            se pede uma jogada de ataque; null se não
 * @param salvaguarda       o que o alvo faz para resistir; null se não resiste
 * @param rolagens          os dados: dano, cura, PV temporários...
 * @param projeteis         quando faz vários ataques, cada um com o próprio dano (Rajada Mística); null se é um só
 * @param rolaDepois        o ataque ou o dano não acontece ao conjurar, só mais tarde
 */
public record Magia(String codigo, String nome, int circulo, EscolaDeMagia escola,
                    boolean concentracao, boolean ritual, Set<String> classes,
                    String tempo, String alcance, String duracao, String componentes, String material,
                    String descricao, String emCirculosMaiores,
                    Ataque ataque, Salvaguarda salvaguarda, Area area, List<RolagemDaMagia> rolagens,
                    Projeteis projeteis, boolean rolaDepois) {

    public enum Ataque { CORPO_A_CORPO, A_DISTANCIA }

    /** O que acontece com o dano ou o efeito quando o alvo passa. OUTRO: só a descrição explica. */
    public enum AoPassar { METADE, NADA, OUTRO }

    public record Salvaguarda(Atributo atributo, AoPassar aoPassar) {

        public Salvaguarda {
            if (atributo == null) {
                throw new IllegalArgumentException("Escolha o atributo da salvaguarda");
            }
            aoPassar = aoPassar == null ? AoPassar.OUTRO : aoPassar;
        }
    }

    public enum Forma { ESFERA, CUBO, CONE, LINHA, CILINDRO }

    /** @param tamanho em pés: o raio da esfera e do cilindro, o lado do cubo, o comprimento do cone e da linha */
    public record Area(Forma forma, int tamanho) {

        public Area {
            if (forma == null || tamanho < 1 || tamanho > 5_000) {
                throw new IllegalArgumentException("A área precisa da forma e de um tamanho de 0,3 a 1500 m");
            }
        }
    }

    /** Quantos ataques: a base e quantos a mais em cada passo (círculo acima ou, no truque, níveis 5, 11 e 17). */
    public record Projeteis(int base, int aMais) {

        public Projeteis {
            if (base < 1 || base > 10 || aMais < 0 || aMais > 5) {
                throw new IllegalArgumentException("Uma magia faz de 1 a 10 ataques, com até 5 a mais por círculo");
            }
        }
    }

    public Magia {
        if (circulo < 0 || circulo > TabelaDeEspacos.CIRCULO_MAXIMO) {
            throw new IllegalArgumentException("Círculo precisa estar entre 0 e 9: " + codigo);
        }
        classes = classes == null ? Set.of() : Set.copyOf(classes);
        rolagens = rolagens == null ? List.of() : List.copyOf(rolagens);
        material = vazioViraNulo(material);
        emCirculosMaiores = vazioViraNulo(emCirculosMaiores);
    }

    public boolean truque() {
        return circulo == 0;
    }

    public boolean daClasse(String codigoDaClasse) {
        return classes.contains(codigoDaClasse);
    }

    /** Se tem alguma coisa para jogar nos dados. */
    public boolean temRolagem() {
        return ataque != null || !rolagens.isEmpty();
    }

    /**
     * Quantos passos a magia cresceu: círculos acima do dela ou, no truque, os níveis 5, 11 e 17 do personagem.
     *
     * @param circuloDoEspaco o espaço usado; menor que o da magia (ritual) conta como o dela
     */
    public int passos(int circuloDoEspaco, int nivelDoPersonagem) {
        if (truque()) {
            return nivelDoPersonagem >= 17 ? 3 : nivelDoPersonagem >= 11 ? 2 : nivelDoPersonagem >= 5 ? 1 : 0;
        }
        return Math.max(0, circuloDoEspaco - circulo);
    }

    /** Quantas vezes joga o ataque e o dano. */
    public int vezes(int passos) {
        return projeteis == null ? 1 : projeteis.base() + projeteis.aMais() * passos;
    }

    /** O que está errado numa magia criada por alguém; as do SRD já vêm certas. */
    public List<String> erros() {
        List<String> erros = new ArrayList<>();
        exigir(erros, escola != null, "Escolha a escola da magia");
        exigir(erros, !classes.isEmpty(), "Escolha pelo menos uma classe que aprende esta magia");
        exigir(erros, descricao != null && !descricao.isBlank(), "Escreva o que a magia faz");
        exigir(erros, tamanho(descricao) <= 10_000, "A descrição pode ter até 10 mil caracteres");
        exigir(erros, tamanho(emCirculosMaiores) <= 2_000, "\"Em círculos maiores\" pode ter até 2 mil caracteres");
        exigir(erros, tamanho(material) <= 500, "O material pode ter até 500 caracteres");
        for (String campo : new String[] {tempo, alcance, duracao, componentes}) {
            exigir(erros, tamanho(campo) <= 80, "Tempo, alcance, duração e componentes podem ter até 80 caracteres cada");
        }
        exigir(erros, rolagens.size() <= 5, "Uma magia pode ter até 5 rolagens");
        exigir(erros, projeteis == null || ataque != null, "Só uma magia de ataque faz vários ataques");
        return erros.stream().distinct().toList();
    }

    private static int tamanho(String texto) {
        return texto == null ? 0 : texto.length();
    }

    private static void exigir(List<String> erros, boolean certo, String mensagem) {
        if (!certo) {
            erros.add(mensagem);
        }
    }

    private static String vazioViraNulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto.strip();
    }
}
