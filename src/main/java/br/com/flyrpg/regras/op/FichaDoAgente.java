package br.com.flyrpg.regras.op;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A ficha pronta, com todas as contas feitas.
 *
 * @param atributos o teste só do atributo, sem perícia
 */
public record FichaDoAgente(int nex, Recursos.Maximos maximos, int limiteDePe, int defesa, Integer esquiva,
                            Integer bloqueio, double deslocamento, int resistenciaADano, int dtDosRituais,
                            Map<Atributo, Teste> atributos, List<PericiaNaFicha> pericias, List<AtaqueDoAgente> ataques, CargaDoAgente carga,
                            Patente patente, List<Integer> itensPorCategoria, Set<Proficiencia> proficiencias,
                            boolean machucado, boolean perturbado) {

    /** @param podeUsar falso nas que só funcionam com treino */
    public record PericiaNaFicha(Pericia pericia, Treino treino, Teste teste, boolean podeUsar) {
    }

    /**
     * @param item        o item na mochila; null no golpe desarmado
     * @param danoCritico só os dados da arma multiplicam
     * @param margem      a partir de que número no d20 é crítico
     */
    public record AtaqueDoAgente(String item, String arma, String nome, Pericia pericia, Teste teste, String dano,
                                 String danoCritico, int margem, int multiplicador, String tipoDeDano, String alcance,
                                 boolean sabeUsar) {
    }

    public PericiaNaFicha pericia(Pericia qual) {
        return pericias.stream().filter(p -> p.pericia() == qual).findFirst().orElseThrow();
    }
}
