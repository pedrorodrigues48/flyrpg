package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Os dados de vida de todas as classes, na ordem delas. Com duas classes, os tamanhos podem ser diferentes. */
public record ReservaDeDados(List<DadosDeVida> porClasse) {

    public ReservaDeDados {
        porClasse = List.copyOf(porClasse);
    }

    public int total() {
        return porClasse.stream().mapToInt(DadosDeVida::total).sum();
    }

    public int gastos() {
        return porClasse.stream().mapToInt(DadosDeVida::gastos).sum();
    }

    public int disponiveis() {
        return total() - gastos();
    }

    /** Juntos por tamanho, do maior para o menor: Guerreiro 3 / Paladino 2 é uma coisa só, 5d10. */
    public List<DadosDeVida> porTamanho() {
        Map<Integer, DadosDeVida> juntos = new TreeMap<>(Comparator.reverseOrder());
        porClasse.forEach(d -> juntos.merge(d.faces(), d,
                (a, b) -> new DadosDeVida(a.faces(), a.total() + b.total(), a.gastos() + b.gastos())));
        return List.copyOf(juntos.values());
    }

    /** Escolhe por quem não disse o tamanho: os maiores primeiro. */
    public Map<Integer, Integer> osMaiores(int quantidade) {
        if (quantidade > disponiveis()) {
            throw new RegraVioladaException(List.of("Só tem " + disponiveis() + " dados de vida, pediu " + quantidade));
        }
        Map<Integer, Integer> escolhidos = new TreeMap<>(Comparator.reverseOrder());
        int faltam = quantidade;
        for (DadosDeVida d : porTamanho()) {
            int quantos = Math.min(faltam, d.disponiveis());
            if (quantos > 0) {
                escolhidos.put(d.faces(), quantos);
                faltam -= quantos;
            }
        }
        return escolhidos;
    }

    /** @param pedidos faces → quantos */
    public ReservaDeDados gastar(Map<Integer, Integer> pedidos) {
        List<DadosDeVida> depois = new ArrayList<>(porClasse);
        pedidos.forEach((faces, quantos) -> {
            if (quantos < 0) {
                throw new IllegalArgumentException("Quantidade de dados não pode ser negativa");
            }
            int faltam = quantos;
            for (int i = 0; i < depois.size() && faltam > 0; i++) {
                DadosDeVida d = depois.get(i);
                if (d.faces() == faces) {
                    int daqui = Math.min(faltam, d.disponiveis());
                    depois.set(i, d.gastar(daqui));
                    faltam -= daqui;
                }
            }
            if (faltam > 0) {
                throw new RegraVioladaException(List.of("Só tem " + (quantos - faltam) + " dados de vida d" + faces
                        + ", pediu " + quantos));
            }
        });
        return new ReservaDeDados(depois);
    }

    /** No descanso longo volta a metade do total do personagem (no mínimo 1), os maiores primeiro. */
    public ReservaDeDados recuperarNoDescansoLongo() {
        List<DadosDeVida> depois = new ArrayList<>(porClasse);
        int voltam = Math.max(1, total() / 2);
        List<Integer> ordem = new ArrayList<>();
        for (int i = 0; i < depois.size(); i++) {
            ordem.add(i);
        }
        ordem.sort(Comparator.comparingInt((Integer i) -> depois.get(i).faces()).reversed());
        for (int i : ordem) {
            DadosDeVida d = depois.get(i);
            int daqui = Math.min(voltam, d.gastos());
            depois.set(i, new DadosDeVida(d.faces(), d.total(), d.gastos() - daqui));
            voltam -= daqui;
        }
        return new ReservaDeDados(depois);
    }
}
