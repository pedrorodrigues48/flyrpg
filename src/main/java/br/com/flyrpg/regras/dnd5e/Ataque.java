package br.com.flyrpg.regras.dnd5e;

import java.util.List;
import java.util.Optional;

/**
 * Um ataque da ficha, com tudo calculado.
 *
 * @param codigo      o código da arma, ou "desarmado"
 * @param segundaMao  se dá para fazer o ataque bônus de quem luta com duas armas
 * @param aDistancia  se a arma é feita para longe (arco, dardo), mesmo que o ataque seja de perto
 * @param desvantagem se a própria arma atrapalha (pesada demais para alguém Pequeno)
 * @param criticoEm   a partir de que número no d20 o acerto é crítico
 * @param avisos      o que a pessoa precisa saber: sem proficiência, pesada demais...
 */
public record Ataque(String codigo, String nome, boolean proficiente, boolean segundaMao, boolean aDistancia, boolean desvantagem, int criticoEm,
                     List<PropriedadeDeArma> propriedades, String especial, List<String> avisos, List<Forma> formas) {

    /** De que jeito a arma está sendo usada. */
    public enum Jeito { CORPO_A_CORPO, DUAS_MAOS, ARREMESSO, DISPARO }

    /**
     * Um jeito de atacar com a arma.
     *
     * @param bonus             o que soma ao d20
     * @param dano              "1d8+3", ou null se não causa dano
     * @param danoCritico       "2d8+3"
     * @param danoSegundaMao    sem o modificador do atributo; null se não pode
     * @param alcance           em pés
     * @param alcanceLongo      em pés, com desvantagem; null se não tem
     */
    public record Forma(Jeito jeito, Atributo atributo, int bonus, String dano, String danoCritico,
                        String danoSegundaMao, String danoCriticoSegundaMao, TipoDeDano tipoDeDano,
                        int alcance, Integer alcanceLongo) {
    }

    public Ataque {
        propriedades = List.copyOf(propriedades);
        avisos = List.copyOf(avisos);
        formas = List.copyOf(formas);
    }

    public Optional<Forma> forma(Jeito jeito) {
        return formas.stream().filter(f -> f.jeito() == jeito).findFirst();
    }
}
