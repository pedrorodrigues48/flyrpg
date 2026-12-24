package br.com.flyrpg.regras.dnd5e;

import static br.com.flyrpg.regras.dnd5e.PropriedadeDeArma.ACUIDADE;
import static br.com.flyrpg.regras.dnd5e.PropriedadeDeArma.ALCANCE;
import static br.com.flyrpg.regras.dnd5e.PropriedadeDeArma.ARREMESSO;
import static br.com.flyrpg.regras.dnd5e.PropriedadeDeArma.DUAS_MAOS;
import static br.com.flyrpg.regras.dnd5e.PropriedadeDeArma.LEVE;
import static br.com.flyrpg.regras.dnd5e.PropriedadeDeArma.PESADA;
import static br.com.flyrpg.regras.dnd5e.PropriedadeDeArma.VERSATIL;

import br.com.flyrpg.dados.ExpressaoDeDados;
import br.com.flyrpg.regras.dnd5e.Ataque.Forma;
import br.com.flyrpg.regras.dnd5e.Ataque.Jeito;
import br.com.flyrpg.regras.dnd5e.Efeito.GrupoDeArmas;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Os ataques de um personagem com as armas que ele carrega, mais o golpe desarmado. */
public final class CalculadoraDeAtaques {

    public static final String DESARMADO = "desarmado";
    /** Alcance corpo a corpo, em pés (1,5 m). */
    public static final int DE_PERTO = 5;

    private static final String MONGE = "monge";
    private static final String BARBARO = "barbaro";
    private static final Set<String> ARCOS = Set.of("arco-curto", "arco-longo");
    private static final Set<String> COM_ATAQUE_EXTRA = Set.of(BARBARO, "guerreiro", MONGE, "paladino", "patrulheiro");

    /**
     * Uma arma do inventário.
     *
     * @param base          o código da arma comum de que ela é feita: é ele que a proficiência confere
     * @param bonusDeAtaque o que os efeitos da própria arma somam ao ataque
     * @param bonusDeDano   e ao dano
     */
    public record ArmaCarregada(String codigo, String nome, String base, Arma arma, int bonusDeAtaque, int bonusDeDano) {

        public ArmaCarregada(String codigo, String nome, Arma arma, int bonusDeAtaque, int bonusDeDano) {
            this(codigo, nome, codigo, arma, bonusDeAtaque, bonusDeDano);
        }
    }

    public List<Ataque> calcular(DadosDaFicha dados, TreinoComArmas treino, List<ArmaCarregada> armas) {
        List<Ataque> ataques = new ArrayList<>();
        armas.forEach(arma -> ataques.add(comArma(dados, treino, arma)));
        ataques.add(desarmado(dados));
        return ataques;
    }

    /** Quantos ataques a ação de Atacar permite, pelo Ataque Extra da classe. */
    public int ataquesPorAcao(DadosDaFicha dados) {
        int guerreiro = dados.nivelEm("guerreiro");
        if (guerreiro >= 11) {
            return guerreiro >= 20 ? 4 : 3;
        }
        // Regra: o Ataque Extra de duas classes não se soma
        return COM_ATAQUE_EXTRA.stream().anyMatch(c -> dados.nivelEm(c) >= 5) ? 2 : 1;
    }

    private Ataque comArma(DadosDaFicha dados, TreinoComArmas treino, ArmaCarregada carregada) {
        Arma arma = carregada.arma();
        boolean proficiente = treino.cobre(carregada.base(), arma);
        boolean deMonge = lutaComoMonge(dados) && armaDeMonge(carregada);
        List<Forma> formas = new ArrayList<>();
        if (arma.aDistancia()) {
            Jeito jeito = arma.tem(ARREMESSO) ? Jeito.ARREMESSO : Jeito.DISPARO;
            formas.add(forma(dados, carregada, jeito, proficiente, false));
        } else {
            formas.add(forma(dados, carregada, Jeito.CORPO_A_CORPO, proficiente, deMonge));
            if (arma.tem(VERSATIL) && !dados.escudo()) {
                formas.add(forma(dados, carregada, Jeito.DUAS_MAOS, proficiente, deMonge));
            }
            if (arma.tem(ARREMESSO)) {
                formas.add(forma(dados, carregada, Jeito.ARREMESSO, proficiente, deMonge));
            }
        }

        // Regra: criaturas Pequenas têm desvantagem com armas pesadas
        boolean pesadaDemais = arma.tem(PESADA) && dados.raca().tamanho() == Tamanho.PEQUENO;
        List<String> avisos = new ArrayList<>();
        if (!proficiente) {
            avisos.add("Sem proficiência: o bônus de proficiência não entra");
        }
        if (pesadaDemais) {
            avisos.add("Pesada demais para o seu tamanho: ataca com desvantagem");
        }
        if (arma.tem(DUAS_MAOS) && dados.escudo()) {
            avisos.add("Precisa das duas mãos: tire o escudo para usar");
        }
        return new Ataque(carregada.codigo(), carregada.nome(), proficiente, podeNaSegundaMao(arma), arma.aDistancia(),
                pesadaDemais, criticoEm(dados),
                List.copyOf(arma.propriedades()), arma.especial(), avisos, formas);
    }

    private Forma forma(DadosDaFicha dados, ArmaCarregada carregada, Jeito jeito, boolean proficiente, boolean deMonge) {
        Arma arma = carregada.arma();
        Atributo atributo = atributoDoAtaque(dados, arma, deMonge);
        int modificador = dados.atributosComEfeitos().modificador(atributo);
        int bonus = modificador + (proficiente ? dados.bonusDeProficiencia() : 0)
                + carregada.bonusDeAtaque() + dosEfeitos(dados, TipoDeEfeito.ATAQUE, carregada, jeito, atributo, false);
        boolean longe = jeito == Jeito.ARREMESSO || jeito == Jeito.DISPARO;
        int alcance = longe ? arma.alcance() : arma.tem(ALCANCE) ? 2 * DE_PERTO : DE_PERTO;
        Integer alcanceLongo = longe ? arma.alcanceLongo() : null;

        String dado = jeito == Jeito.DUAS_MAOS ? arma.danoVersatil() : arma.dano();
        if (dado == null) {
            return new Forma(jeito, atributo, bonus, null, null, null, null, null, alcance, alcanceLongo);
        }
        if (deMonge) {
            dado = oMaior(dado, dadoDeMonge(dados.nivelEm(MONGE)));
        }
        int extrasNoCritico = arma.aDistancia() ? 0 : dadosExtrasNoCritico(dados);
        int bonusDeDano = carregada.bonusDeDano() + dosEfeitos(dados, TipoDeEfeito.DANO, carregada, jeito, atributo, false);
        String naSegundaMao = null;
        String criticoNaSegundaMao = null;
        if (podeNaSegundaMao(arma) && jeito != Jeito.DUAS_MAOS) {
            // Regra: o ataque bônus não soma o modificador ao dano, a não ser que seja negativo
            boolean soma = dados.efeitos().stream().anyMatch(e -> e.tipo() == TipoDeEfeito.MODIFICADOR_NA_SEGUNDA_MAO);
            int bonusDoDano = (soma ? modificador : Math.min(0, modificador)) + carregada.bonusDeDano()
                    + dosEfeitos(dados, TipoDeEfeito.DANO, carregada, jeito, atributo, true);
            naSegundaMao = Dano.somar(dado, bonusDoDano);
            criticoNaSegundaMao = critico(dado, extrasNoCritico, bonusDoDano);
        }
        int bonusDoDano = modificador + bonusDeDano;
        return new Forma(jeito, atributo, bonus, Dano.somar(dado, bonusDoDano), critico(dado, extrasNoCritico, bonusDoDano),
                naSegundaMao, criticoNaSegundaMao, arma.tipoDeDano(), alcance, alcanceLongo);
    }

    /** O que os itens em uso e as características somam aos ataques com esta arma. */
    private static int dosEfeitos(DadosDaFicha dados, TipoDeEfeito tipo, ArmaCarregada carregada, Jeito jeito,
                                  Atributo atributo, boolean segundaMao) {
        return dados.efeitos().stream().filter(e -> e.tipo() == tipo && (e.alvo() == null
                        || valeNo(GrupoDeArmas.valueOf(e.alvo()), carregada, jeito, atributo, segundaMao)))
                .mapToInt(Efeito::valor).sum();
    }

    private static boolean valeNo(GrupoDeArmas grupo, ArmaCarregada carregada, Jeito jeito, Atributo atributo,
                                  boolean segundaMao) {
        return switch (grupo) {
            case CORPO_A_CORPO -> jeito == Jeito.CORPO_A_CORPO || jeito == Jeito.DUAS_MAOS;
            case A_DISTANCIA -> carregada.arma().aDistancia();
            case ARCOS -> ARCOS.contains(carregada.base());
            case CORPO_A_CORPO_COM_FORCA -> atributo == Atributo.FORCA
                    && (jeito == Jeito.CORPO_A_CORPO || jeito == Jeito.DUAS_MAOS);
            // Regra do Duelo: uma arma corpo a corpo em uma mão e nenhuma outra arma
            case UMA_MAO -> !carregada.arma().aDistancia() && !carregada.arma().tem(DUAS_MAOS)
                    && jeito != Jeito.DUAS_MAOS && !segundaMao;
        };
    }

    /** Regra: 1 + FOR de concussão, com proficiência para todos. O Monge usa o dado das artes marciais. */
    private Ataque desarmado(DadosDaFicha dados) {
        boolean monge = lutaComoMonge(dados);
        Atributo atributo = monge ? oMelhor(dados, Atributo.FORCA, Atributo.DESTREZA) : Atributo.FORCA;
        int modificador = dados.atributosComEfeitos().modificador(atributo);
        String dado = monge ? dadoDeMonge(dados.nivelEm(MONGE)) : "1";
        int bonusDoDano = modificador + (atributo != Atributo.FORCA ? 0 : dados.efeitos().stream()
                .filter(e -> e.tipo() == TipoDeEfeito.DANO && GrupoDeArmas.CORPO_A_CORPO_COM_FORCA.name().equals(e.alvo()))
                .mapToInt(Efeito::valor).sum());
        Forma golpe = new Forma(Jeito.CORPO_A_CORPO, atributo, modificador + dados.bonusDeProficiencia(),
                Dano.somar(dado, bonusDoDano), critico(dado, dadosExtrasNoCritico(dados), bonusDoDano), null, null,
                TipoDeDano.CONCUSSAO, DE_PERTO, null);
        return new Ataque(DESARMADO, "Golpe desarmado", true, false, false, false, criticoEm(dados), List.of(), null, List.of(), List.of(golpe));
    }

    private static Atributo atributoDoAtaque(DadosDaFicha dados, Arma arma, boolean deMonge) {
        if (arma.tem(ACUIDADE) || deMonge) {
            return oMelhor(dados, Atributo.FORCA, Atributo.DESTREZA);
        }
        return arma.aDistancia() ? Atributo.DESTREZA : Atributo.FORCA;
    }

    private static Atributo oMelhor(DadosDaFicha dados, Atributo um, Atributo outro) {
        return dados.atributosComEfeitos().modificador(outro) > dados.atributosComEfeitos().modificador(um) ? outro : um;
    }

    /** Regra: só o 20 natural, a não ser que algo aumente a margem (Crítico Aprimorado). */
    private static int criticoEm(DadosDaFicha dados) {
        return dados.efeitos().stream().filter(e -> e.tipo() == TipoDeEfeito.CRITICO).mapToInt(Efeito::valor).min().orElse(20);
    }

    /** Se os dados a mais desta característica cabem num ataque com esta arma. */
    public static boolean serve(Caracteristica.QuandoDoExtra quando, Ataque ataque, Forma forma) {
        boolean desarmado = ataque.codigo().equals(DESARMADO);
        boolean dePerto = forma.jeito() == Jeito.CORPO_A_CORPO || forma.jeito() == Jeito.DUAS_MAOS;
        return forma.dano() != null && !desarmado && switch (quando) {
            case ARMA -> true;
            case CORPO_A_CORPO -> dePerto;
            case FURTIVO -> ataque.propriedades().contains(ACUIDADE) || ataque.aDistancia();
        };
    }

    private static String critico(String dado, int dadosExtras, int bonus) {
        return Dano.somar(Dano.comMaisDados(Dano.critico(dado), dadosExtras), bonus);
    }

    /** Meio-Orc (Ataques Selvagens) e Bárbaro a partir do nível 9 (Crítico Brutal): só corpo a corpo. */
    private static int dadosExtrasNoCritico(DadosDaFicha dados) {
        int extras = dados.raca().codigo().equals("meio-orc") ? 1 : 0;
        int barbaro = dados.nivelEm(BARBARO);
        if (barbaro >= 9) {
            extras += barbaro >= 17 ? 3 : barbaro >= 13 ? 2 : 1;
        }
        return extras;
    }

    private static boolean podeNaSegundaMao(Arma arma) {
        return arma.tem(LEVE) && !arma.aDistancia() && arma.dano() != null;
    }

    /** Artes marciais: só sem armadura e sem escudo. */
    private static boolean lutaComoMonge(DadosDaFicha dados) {
        return dados.nivelEm(MONGE) > 0 && dados.armadura() == null && !dados.escudo();
    }

    /** Regra: espadas curtas e armas simples corpo a corpo que não sejam pesadas nem de duas mãos. */
    private static boolean armaDeMonge(ArmaCarregada carregada) {
        Arma arma = carregada.arma();
        return carregada.base().equals("espada-curta")
                || (arma.categoria() == CategoriaDeArma.SIMPLES && !arma.aDistancia() && !arma.tem(PESADA) && !arma.tem(DUAS_MAOS));
    }

    static String dadoDeMonge(int nivel) {
        return nivel >= 17 ? "1d10" : nivel >= 11 ? "1d8" : nivel >= 5 ? "1d6" : "1d4";
    }

    private static String oMaior(String dadoDaArma, String dadoDoMonge) {
        return media(dadoDoMonge) > media(dadoDaArma) ? dadoDoMonge : dadoDaArma;
    }

    private static double media(String dano) {
        return Dano.fixo(dano) ? Integer.parseInt(dano) : ExpressaoDeDados.ler(dano).media();
    }
}
