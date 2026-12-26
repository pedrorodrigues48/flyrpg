package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * As moedas do personagem. Imutável: cada operação devolve uma bolsa nova.
 */
public record Bolsa(int pc, int pp, int pe, int po, int pl) {

    /** Do maior pro menor: a ordem em que se paga. */
    private static final List<Moeda> DA_MAIOR_PRA_MENOR = List.of(Moeda.PL, Moeda.PO, Moeda.PE, Moeda.PP, Moeda.PC);

    /** O troco vem nessas moedas (ninguém devolve troco em electro). */
    private static final List<Moeda> MOEDAS_DE_TROCO = List.of(Moeda.PO, Moeda.PP, Moeda.PC);

    public static final Bolsa VAZIA = new Bolsa(0, 0, 0, 0, 0);

    public Bolsa {
        if (pc < 0 || pp < 0 || pe < 0 || po < 0 || pl < 0) {
            throw new IllegalArgumentException("Quantidade de moedas não pode ser negativa");
        }
    }

    public int quantidade(Moeda moeda) {
        return switch (moeda) {
            case PC -> pc;
            case PP -> pp;
            case PE -> pe;
            case PO -> po;
            case PL -> pl;
        };
    }

    public Bolsa adicionar(Moeda moeda, int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("Pra tirar moedas use remover");
        }
        return com(moeda, quantidade(moeda) + quantidade);
    }

    public Bolsa adicionar(Preco preco) {
        return adicionar(preco.moeda(), preco.quantidade());
    }

    public Bolsa remover(Moeda moeda, int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("Pra pôr moedas use adicionar");
        }
        if (quantidade > quantidade(moeda)) {
            throw new RegraVioladaException(List.of(
                    "Só tem " + quantidade(moeda) + " " + moeda + ", não dá pra tirar " + quantidade));
        }
        return com(moeda, quantidade(moeda) - quantidade);
    }

    public Bolsa mais(Bolsa outra) {
        Bolsa soma = this;
        for (Moeda moeda : Moeda.values()) {
            soma = soma.adicionar(moeda, outra.quantidade(moeda));
        }
        return soma;
    }

    /** Tira estas moedas, exatamente destes tipos: sem troco. */
    public Bolsa menos(Bolsa outra) {
        Bolsa resto = this;
        for (Moeda moeda : Moeda.values()) {
            resto = resto.remover(moeda, outra.quantidade(moeda));
        }
        return resto;
    }

    /** A parte de cada um, moeda por moeda. O que não divide certo fica de fora. */
    public Bolsa parteDe(int quantos) {
        if (quantos < 1) {
            throw new IllegalArgumentException("Precisa de pelo menos uma pessoa para dividir");
        }
        return new Bolsa(pc / quantos, pp / quantos, pe / quantos, po / quantos, pl / quantos);
    }

    public Bolsa vezes(int quantas) {
        return new Bolsa(Math.multiplyExact(pc, quantas), Math.multiplyExact(pp, quantas),
                Math.multiplyExact(pe, quantas), Math.multiplyExact(po, quantas), Math.multiplyExact(pl, quantas));
    }

    /** Um valor em cobre nas moedas do dia a dia: ouro, prata e cobre. */
    public static Bolsa comValor(long emPc) {
        Bolsa bolsa = VAZIA;
        for (Moeda moeda : MOEDAS_DE_TROCO) {
            bolsa = bolsa.adicionar(moeda, Math.toIntExact(emPc / moeda.valorEmPc()));
            emPc %= moeda.valorEmPc();
        }
        return bolsa;
    }

    /** "5 pp, 50 po"; vazia, um texto vazio. */
    public String escrita() {
        return Arrays.stream(Moeda.values()).filter(m -> quantidade(m) > 0)
                .map(m -> quantidade(m) + " " + m.name().toLowerCase()).collect(Collectors.joining(", "));
    }

    /** Valor de tudo, em peças de cobre. */
    public long valorEmPc() {
        long total = 0;
        for (Moeda moeda : Moeda.values()) {
            total += (long) quantidade(moeda) * moeda.valorEmPc();
        }
        return total;
    }

    public int totalDeMoedas() {
        return pc + pp + pe + po + pl;
    }

    /** 50 moedas pesam 1 libra. */
    public double pesoEmLibras() {
        return (double) totalDeMoedas() / Moeda.MOEDAS_POR_LIBRA;
    }

    /**
     * Paga o preço e devolve a bolsa que sobra.
     * Usa primeiro as moedas maiores sem passar do preço; se faltar um resto,
     * quebra a menor moeda que cobre esse resto e recebe o troco em PO, PP e PC.
     */
    public Bolsa pagar(Preco preco) {
        long valor = valorEmPc();
        if (preco.emPc() > valor) {
            throw new RegraVioladaException(List.of("Moedas insuficientes: o preço é " + preco
                    + " (" + preco.emPc() + " PC) e a bolsa vale " + valor + " PC"));
        }
        Bolsa bolsa = this;
        int restante = preco.emPc();

        for (Moeda moeda : DA_MAIOR_PRA_MENOR) {
            int usar = Math.min(bolsa.quantidade(moeda), restante / moeda.valorEmPc());
            bolsa = bolsa.com(moeda, bolsa.quantidade(moeda) - usar);
            restante -= usar * moeda.valorEmPc();
        }
        if (restante == 0) {
            return bolsa;
        }

        // Toda moeda que sobrou vale mais que o resto: quebra a menor delas
        Moeda quebrada = menorMoedaQueSobrou(bolsa);
        bolsa = bolsa.com(quebrada, bolsa.quantidade(quebrada) - 1);
        int troco = quebrada.valorEmPc() - restante;
        for (Moeda moeda : MOEDAS_DE_TROCO) {
            bolsa = bolsa.adicionar(moeda, troco / moeda.valorEmPc());
            troco %= moeda.valorEmPc();
        }
        return bolsa;
    }

    private static Moeda menorMoedaQueSobrou(Bolsa bolsa) {
        for (Moeda moeda : Moeda.values()) {
            if (bolsa.quantidade(moeda) > 0) {
                return moeda;
            }
        }
        throw new IllegalStateException("A bolsa tinha valor suficiente, mas ficou sem moedas");
    }

    private Bolsa com(Moeda moeda, int quantidade) {
        return switch (moeda) {
            case PC -> new Bolsa(quantidade, pp, pe, po, pl);
            case PP -> new Bolsa(pc, quantidade, pe, po, pl);
            case PE -> new Bolsa(pc, pp, quantidade, po, pl);
            case PO -> new Bolsa(pc, pp, pe, quantidade, pl);
            case PL -> new Bolsa(pc, pp, pe, po, quantidade);
        };
    }
}
