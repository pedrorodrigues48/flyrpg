package br.com.flyrpg.regras.dnd5e;

import br.com.flyrpg.regras.RegraVioladaException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Os espaços de magia do personagem agora: quantos tem e quantos já gastou, por círculo.
 * Imutável: gastar ou recuperar devolve espaços novos.
 *
 * @param maximo  círculo → quantos espaços o nível dá
 * @param usados  círculo → quantos já foram gastos
 * @param dePacto espaços do Bruxo, que voltam também no descanso curto
 */
public record Espacos(Map<Integer, Integer> maximo, Map<Integer, Integer> usados, boolean dePacto) {

    public static final Espacos NENHUM = new Espacos(Map.of(), Map.of(), false);

    public Espacos {
        maximo = Map.copyOf(maximo);
        usados = Map.copyOf(usados);
        for (Map.Entry<Integer, Integer> gasto : usados.entrySet()) {
            int circulo = gasto.getKey();
            if (gasto.getValue() < 0 || gasto.getValue() > maximo.getOrDefault(circulo, 0)) {
                throw new IllegalArgumentException("Gastos do círculo " + circulo + " fora do limite: " + gasto.getValue());
            }
        }
    }

    /** Todos os espaços cheios, como depois de um descanso longo. */
    public static Espacos cheios(TipoDeConjurador tipo, int nivel) {
        return new Espacos(TabelaDeEspacos.maximos(tipo, nivel), Map.of(), tipo == TipoDeConjurador.PACTO);
    }

    public int maximoNo(int circulo) {
        return maximo.getOrDefault(circulo, 0);
    }

    public int disponiveisNo(int circulo) {
        return maximoNo(circulo) - usados.getOrDefault(circulo, 0);
    }

    /** O círculo mais alto em que a classe tem espaço (0 se nenhum). */
    public int circuloMaisAlto() {
        return maximo.keySet().stream().mapToInt(Integer::intValue).max().orElse(0);
    }

    public Espacos gastar(int circulo) {
        if (disponiveisNo(circulo) == 0) {
            String motivo = maximoNo(circulo) == 0
                    ? "Não tem espaço de magia de " + circulo + "º círculo"
                    : "Os espaços de " + circulo + "º círculo acabaram";
            throw new RegraVioladaException(List.of(motivo));
        }
        Map<Integer, Integer> novosUsados = new HashMap<>(usados);
        novosUsados.merge(circulo, 1, Integer::sum);
        return new Espacos(maximo, novosUsados, dePacto);
    }

    public Espacos recuperarTodos() {
        return new Espacos(maximo, Map.of(), dePacto);
    }
}
