package br.com.flyrpg.regras.dnd5e;

import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Set;

/**
 * A parte de arma de um item.
 *
 * @param aDistancia   feita para disparar (arco, besta, dardo); as outras são corpo a corpo, mesmo se arremessáveis
 * @param dano         os dados, como "1d8"; null se a arma não causa dano (a rede)
 * @param danoVersatil os dados com as duas mãos; null se não é versátil
 * @param alcance      em pés, de disparo ou arremesso; null se só serve de perto
 * @param alcanceLongo até onde dá para atacar com desvantagem
 * @param especial     a regra própria da arma, em texto, ou null
 */
public record Arma(CategoriaDeArma categoria, boolean aDistancia, String dano, String danoVersatil,
                   TipoDeDano tipoDeDano, Set<PropriedadeDeArma> propriedades,
                   Integer alcance, Integer alcanceLongo, String especial) {

    public static final int ALCANCE_MAXIMO = 5_000;

    public Arma {
        propriedades = emOrdem(propriedades);
        dano = vazioViraNulo(dano);
        danoVersatil = vazioViraNulo(danoVersatil);
        especial = vazioViraNulo(especial);
        exigir(categoria != null, "Escolha se a arma é simples ou marcial");
        exigir((dano == null) == (tipoDeDano == null), "O dano da arma precisa dos dados e do tipo");
        conferirDano(dano);
        conferirDano(danoVersatil);
        exigir(propriedades.contains(PropriedadeDeArma.VERSATIL) == (danoVersatil != null),
                "Arma versátil precisa do dano com as duas mãos, e só ela tem esse dano");
        boolean vaiLonge = aDistancia || propriedades.contains(PropriedadeDeArma.ARREMESSO);
        exigir(!vaiLonge || alcance != null, "Informe o alcance de arremesso ou de disparo");
        if (!vaiLonge) {
            alcance = null;
            alcanceLongo = null;
        }
        exigir(alcance == null || (alcance > 0 && alcance <= ALCANCE_MAXIMO), "O alcance vai de 1 a 5000 pés");
        exigir(alcanceLongo == null || (alcanceLongo >= alcance && alcanceLongo <= ALCANCE_MAXIMO),
                "O alcance longo não pode ser menor que o normal");
        exigir(especial == null || especial.length() <= 2_000, "A regra especial pode ter até 2 mil caracteres");
    }

    public boolean tem(PropriedadeDeArma propriedade) {
        return propriedades.contains(propriedade);
    }

    private static Set<PropriedadeDeArma> emOrdem(Collection<PropriedadeDeArma> propriedades) {
        EnumSet<PropriedadeDeArma> conjunto = EnumSet.noneOf(PropriedadeDeArma.class);
        if (propriedades != null) {
            conjunto.addAll(propriedades);
        }
        return Collections.unmodifiableSet(conjunto);
    }

    private static String vazioViraNulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto.strip();
    }

    private static void conferirDano(String dados) {
        if (dados != null) {
            Dano.conferir(dados);
        }
    }

    private static void exigir(boolean certo, String mensagem) {
        if (!certo) {
            throw new IllegalArgumentException(mensagem);
        }
    }
}
