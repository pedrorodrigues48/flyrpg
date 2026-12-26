package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.List;

/**
 * O PV do personagem agora, e os testes contra a morte quando cai a 0. Imutável.
 * O PV máximo não fica aqui: ele é calculado pela ficha e passado pra cada operação.
 *
 * @param atual        PV atual, de 0 ao máximo
 * @param temporarios  PV temporários: absorvem dano primeiro e não se somam entre si
 * @param sucessos     sucessos nos testes contra a morte (3 = estável)
 * @param falhas       falhas nos testes contra a morte (3 = morto)
 * @param morto        morreu (3 falhas ou dano massivo)
 */
public record PontosDeVida(int atual, int temporarios, int sucessos, int falhas, boolean morto) {

    public static final int TESTES_PRA_DECIDIR = 3;
    public static final int CD_CONTRA_MORTE = 10;

    public PontosDeVida {
        if (atual < 0 || temporarios < 0) {
            throw new IllegalArgumentException("PV não fica negativo");
        }
        if (sucessos < 0 || sucessos > TESTES_PRA_DECIDIR || falhas < 0 || falhas > TESTES_PRA_DECIDIR) {
            throw new IllegalArgumentException("Testes contra a morte vão de 0 a 3");
        }
    }

    public static PontosDeVida cheios(int pvMaximo) {
        return new PontosDeVida(pvMaximo, 0, 0, 0, false);
    }

    /** A 0 PV e vivo: inconsciente. */
    public boolean caido() {
        return atual == 0 && !morto;
    }

    /** A 0 PV, vivo e com 3 sucessos: não rola mais testes. */
    public boolean estavel() {
        return caido() && sucessos == TESTES_PRA_DECIDIR;
    }

    /**
     * Leva dano. Os temporários absorvem primeiro. Se o dano que sobra depois de zerar
     * o PV for igual ou maior que o PV máximo, é morte na hora (dano massivo).
     * Quem já está a 0 PV ganha uma falha (duas se for crítico).
     */
    public PontosDeVida sofrerDano(int dano, int pvMaximo, boolean critico) {
        if (dano < 0) {
            throw new IllegalArgumentException("Dano não pode ser negativo; pra curar use curar");
        }
        if (morto || dano == 0) {
            return this;
        }
        int absorvido = Math.min(temporarios, dano);
        int restante = dano - absorvido;
        int novosTemporarios = temporarios - absorvido;
        if (restante == 0) {
            return new PontosDeVida(atual, novosTemporarios, sucessos, falhas, false);
        }
        if (atual > 0) {
            int sobra = restante - atual;
            if (sobra <= 0) {
                return new PontosDeVida(atual - restante, novosTemporarios, 0, 0, false);
            }
            boolean massivo = sobra >= pvMaximo;
            return new PontosDeVida(0, novosTemporarios, 0, 0, massivo);
        }
        // Já estava caído
        if (restante >= pvMaximo) {
            return new PontosDeVida(0, novosTemporarios, sucessos, falhas, true);
        }
        return comFalhas(novosTemporarios, falhas + (critico ? 2 : 1));
    }

    /** Cura até o máximo. Quem estava caído acorda e zera os testes contra a morte. */
    public PontosDeVida curar(int quantidade, int pvMaximo) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("Cura não pode ser negativa");
        }
        if (morto) {
            throw new RegraVioladaException(List.of("Morto não recupera PV: só com magia, como Revivificar"));
        }
        if (quantidade == 0) {
            return this;
        }
        return new PontosDeVida(Math.min(pvMaximo, atual + quantidade), temporarios, 0, 0, false);
    }

    /** PV temporários não se somam: fica o maior. */
    public PontosDeVida ganharTemporarios(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("PV temporário não pode ser negativo");
        }
        return new PontosDeVida(atual, Math.max(temporarios, quantidade), sucessos, falhas, morto);
    }

    /** Os PV temporários acabam (fim da magia, fim do efeito): some só deles, nunca do PV de verdade. */
    public PontosDeVida perderTemporarios(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("Não dá para perder PV temporário negativo");
        }
        return new PontosDeVida(atual, Math.max(0, temporarios - quantidade), sucessos, falhas, morto);
    }

    /**
     * Um teste contra a morte, com o d20 já rolado (sem modificadores).
     * 10 ou mais: sucesso. 1: duas falhas. 20: volta com 1 PV.
     */
    public PontosDeVida testeContraMorte(int d20) {
        if (d20 < 1 || d20 > 20) {
            throw new IllegalArgumentException("O d20 vai de 1 a 20, veio " + d20);
        }
        if (!caido()) {
            throw new RegraVioladaException(List.of("Só faz teste contra a morte quem está caído a 0 PV"));
        }
        if (estavel()) {
            throw new RegraVioladaException(List.of("Já está estável: não precisa mais rolar"));
        }
        if (d20 == 20) {
            return new PontosDeVida(1, temporarios, 0, 0, false);
        }
        if (d20 == 1) {
            return comFalhas(temporarios, falhas + 2);
        }
        if (d20 >= CD_CONTRA_MORTE) {
            return new PontosDeVida(0, temporarios, sucessos + 1, falhas, false);
        }
        return comFalhas(temporarios, falhas + 1);
    }

    /** Alguém estabilizou (Medicina CD 10, Poupar os Moribundos): para de rolar, mas segue a 0 PV. */
    public PontosDeVida estabilizar() {
        if (!caido()) {
            throw new RegraVioladaException(List.of("Só dá pra estabilizar quem está caído a 0 PV"));
        }
        return new PontosDeVida(0, temporarios, TESTES_PRA_DECIDIR, 0, false);
    }

    private PontosDeVida comFalhas(int novosTemporarios, int novasFalhas) {
        int limitadas = Math.min(TESTES_PRA_DECIDIR, novasFalhas);
        return new PontosDeVida(0, novosTemporarios, sucessos, limitadas, limitadas == TESTES_PRA_DECIDIR);
    }
}
