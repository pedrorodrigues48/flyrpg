package br.com.flyrpg.regras.op;

/**
 * @param margem a partir de que número no d20 o acerto é crítico
 */
public record ArmaDoAgente(String codigo, String nome, int categoria, String dano, String danoComDuasMaos, int margem,
                           int multiplicador, String alcance, String tipoDeDano, int espacos, Empunhadura empunhadura,
                           Proficiencia proficiencia, Uso uso, boolean agil, boolean arremesso, String municao) {

    public enum Empunhadura { LEVE, UMA_MAO, DUAS_MAOS }

    public enum Uso { CORPO_A_CORPO, DISPARO, FOGO }

    public static final ArmaDoAgente DESARMADO = new ArmaDoAgente("desarmado", "Desarmado", 0, AConferir.DANO_DESARMADO,
            null, 20, 2, null, "Impacto", 0, Empunhadura.LEVE, Proficiencia.ARMAS_SIMPLES, Uso.CORPO_A_CORPO,
            false, false, null);
}
