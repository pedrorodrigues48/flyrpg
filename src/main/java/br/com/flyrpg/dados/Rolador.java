package br.com.flyrpg.dados;

import java.util.ArrayList;
import java.util.List;

import br.com.flyrpg.dados.ExpressaoDeDados.GrupoDeDados;
import br.com.flyrpg.dados.Rolagem.DadoRolado;

/** Rola uma expressão de dados, com ou sem vantagem. */
public final class Rolador {

    private final FonteAleatoria fonte;

    public Rolador(FonteAleatoria fonte) {
        this.fonte = fonte;
    }

    public Rolagem rolar(String expressao) {
        return rolar(ExpressaoDeDados.ler(expressao), Modo.NORMAL);
    }

    public Rolagem rolar(String expressao, Modo modo) {
        return rolar(ExpressaoDeDados.ler(expressao), modo);
    }

    public Rolagem rolar(ExpressaoDeDados expressao, Modo modo) {
        boolean ficaUm = modo == Modo.FICA_O_MAIOR || modo == Modo.FICA_O_MENOR;
        if (ficaUm && expressao.quantidadeDeD20() < 1) {
            throw new IllegalArgumentException("Ficar com um dado só pede pelo menos um d20, veio: " + expressao);
        }
        // Regra: vantagem e desvantagem valem para um único d20.
        if (!ficaUm && modo != Modo.NORMAL && expressao.quantidadeDeD20() != 1) {
            throw new IllegalArgumentException(
                    "Vantagem e desvantagem só valem pra expressões com um d20, veio: " + expressao);
        }

        List<DadoRolado> dados = new ArrayList<>();
        for (GrupoDeDados grupo : expressao.grupos()) {
            for (int i = 0; i < grupo.quantidade(); i++) {
                if (grupo.faces() == 20 && !ficaUm && modo != Modo.NORMAL) {
                    dados.addAll(rolarD20Duplo(grupo.sinal(), modo));
                } else {
                    dados.add(new DadoRolado(grupo.faces(), rolarUm(grupo.faces()), grupo.sinal(), false));
                }
            }
        }

        if (ficaUm) {
            deixarUm(dados, modo == Modo.FICA_O_MAIOR);
        }

        int total = expressao.bonus();
        for (DadoRolado dado : dados) {
            if (!dado.descartado()) {
                total += dado.sinal() * dado.valor();
            }
        }
        return new Rolagem(expressao.toString(), modo, dados, expressao.bonus(), total);
    }

    /** Dos d20, vale um só; os outros aparecem descartados. */
    private static void deixarUm(List<DadoRolado> dados, boolean oMaior) {
        int fica = -1;
        for (int i = 0; i < dados.size(); i++) {
            boolean melhor = fica < 0 || (oMaior ? dados.get(i).valor() > dados.get(fica).valor()
                    : dados.get(i).valor() < dados.get(fica).valor());
            if (dados.get(i).faces() == 20 && melhor) {
                fica = i;
            }
        }
        for (int i = 0; i < dados.size(); i++) {
            DadoRolado dado = dados.get(i);
            if (dado.faces() == 20 && i != fica) {
                dados.set(i, new DadoRolado(20, dado.valor(), dado.sinal(), true));
            }
        }
    }

    private List<DadoRolado> rolarD20Duplo(int sinal, Modo modo) {
        int primeiro = rolarUm(20);
        int segundo = rolarUm(20);
        boolean ficaOPrimeiro = modo == Modo.VANTAGEM ? primeiro >= segundo : primeiro <= segundo;
        return List.of(
                new DadoRolado(20, primeiro, sinal, !ficaOPrimeiro),
                new DadoRolado(20, segundo, sinal, ficaOPrimeiro));
    }

    private int rolarUm(int faces) {
        int valor = fonte.rolar(faces);
        if (valor < 1 || valor > faces) {
            throw new IllegalStateException("A fonte devolveu " + valor + " num d" + faces);
        }
        return valor;
    }
}
