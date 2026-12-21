package br.com.flyrpg.regras.dnd5e;

/**
 * Um monstro do bestiário: o suficiente para o mestre rodar o combate.
 *
 * @param pv           pontos de vida médios
 * @param dadosDeVida  a fórmula, como "2d8+6"
 * @param deslocamento em pés, como no livro (a tela mostra em metros)
 * @param nd           nível de desafio: "0", "1/8", "1/4", "1/2", "1" a "30"
 * @param acoes        traços e ações, em texto
 */
public record Monstro(String codigo, String nome, String tamanho, String tipo, String alinhamento,
                      int classeDeArmadura, int pv, String dadosDeVida, int deslocamento,
                      Atributos atributos, String nd, String acoes) {

    public Monstro {
        if (!NivelDeDesafio.valido(nd)) {
            throw new IllegalArgumentException("Nível de desafio desconhecido: " + nd);
        }
    }

    public int xp() {
        return NivelDeDesafio.xp(nd);
    }
}
