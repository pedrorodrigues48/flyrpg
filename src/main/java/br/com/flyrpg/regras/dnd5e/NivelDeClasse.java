package br.com.flyrpg.regras.dnd5e;

/** Quantos níveis o personagem tem em uma classe. A primeira da lista é a classe com que ele começou. */
public record NivelDeClasse(Classe classe, int nivel) {

    public NivelDeClasse {
        Proficiencia.bonusPorNivel(nivel); // recusa nível fora de 1 a 20
    }

    public boolean ehDe(String codigo) {
        return classe.codigo().equals(codigo);
    }
}
