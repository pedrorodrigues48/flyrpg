package br.com.flyrpg.regras.dnd5e;

import java.util.ArrayList;
import java.util.List;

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
        if (nd == null || !NivelDeDesafio.valido(nd)) {
            throw new IllegalArgumentException("Nível de desafio desconhecido: " + nd);
        }
    }

    /** O que não faz sentido num monstro criado por alguém, em português; vazio se está certo. */
    public List<String> erros() {
        List<String> erros = new ArrayList<>();
        if (tamanho == null || tamanho.isBlank()) {
            erros.add("Informe o tamanho");
        }
        if (tipo == null || tipo.isBlank()) {
            erros.add("Informe o tipo");
        }
        if (atributos == null) {
            erros.add("Informe os atributos");
        }
        if (classeDeArmadura < 1 || classeDeArmadura > 40) {
            erros.add("A CA vai de 1 a 40");
        }
        if (pv < 1 || pv > 9999) {
            erros.add("O PV vai de 1 a 9999");
        }
        if (deslocamento < 0 || deslocamento > 500) {
            erros.add("O deslocamento vai de 0 a 500 pés");
        }
        if (acoes != null && acoes.length() > 20_000) {
            erros.add("Ações e traços podem ter até 20 mil caracteres");
        }
        return erros;
    }

    public int xp() {
        return NivelDeDesafio.xp(nd);
    }
}
