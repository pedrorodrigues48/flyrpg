package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.List;

/**
 * Os dados de vida do personagem: um por nível, gastos no descanso curto pra recuperar PV.
 *
 * @param faces  o dado da classe (Guerreiro: 10)
 * @param total  quantos tem (= nível)
 * @param gastos quantos já gastou
 */
public record DadosDeVida(int faces, int total, int gastos) {

    public DadosDeVida {
        if (total < 1 || gastos < 0 || gastos > total) {
            throw new IllegalArgumentException("Dados de vida: total " + total + ", gastos " + gastos);
        }
    }

    public static DadosDeVida cheios(Classe classe, int nivel) {
        return new DadosDeVida(classe.dadoDeVida(), nivel, 0);
    }

    public int disponiveis() {
        return total - gastos;
    }

    public DadosDeVida gastar(int quantidade) {
        if (quantidade > disponiveis()) {
            throw new RegraVioladaException(List.of("Só tem " + disponiveis() + " dados de vida, pediu " + quantidade));
        }
        return new DadosDeVida(faces, total, gastos + quantidade);
    }

    /** No descanso longo volta a metade do total (no mínimo 1). */
    public DadosDeVida recuperarNoDescansoLongo() {
        int recupera = Math.max(1, total / 2);
        return new DadosDeVida(faces, total, Math.max(0, gastos - recupera));
    }
}
