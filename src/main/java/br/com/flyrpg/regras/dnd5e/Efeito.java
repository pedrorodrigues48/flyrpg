package br.com.flyrpg.regras.dnd5e;

import java.util.ArrayList;
import java.util.List;

/**
 * Um efeito escolhido na lista fechada, ex.: ATRIBUTO / FORCA / +2.
 *
 * @param alvo  o que o efeito muda, quando o tipo pede um (ver TipoDeEfeito); senão, null
 * @param valor quanto soma ou quantos usos; null em RESISTENCIA, MAGIA_CONCEDIDA, proficiências e afins
 */
public record Efeito(TipoDeEfeito tipo, String alvo, Integer valor) {

    public static final int MAXIMO_POR_CONTEUDO = 20;

    private static final int BONUS_MAXIMO = 10;
    private static final int PV_MAXIMO = 500;
    private static final int DESLOCAMENTO_MAXIMO = 120;
    private static final int USOS_MAXIMOS = 20;

    /** O alvo da CA que só vale sem armadura e sem escudo. */
    public static final String SEM_ARMADURA = "SEM_ARMADURA";

    public Efeito {
        alvo = alvo == null || alvo.isBlank() ? null : alvo.strip();
    }

    /** O que está errado neste efeito, em português; vazio se está certo. */
    public List<String> erros() {
        if (tipo == null) {
            return List.of("Escolha o tipo do efeito");
        }
        return switch (tipo) {
            case CA -> juntar(alvo == null || alvo.equals(SEM_ARMADURA) ? null : "Na CA, o único alvo é " + SEM_ARMADURA,
                    soma(BONUS_MAXIMO));
            case ATAQUE, DANO -> juntar(alvo == null ? null : alvoEm(GrupoDeArmas.class, "um grupo de armas"),
                    soma(BONUS_MAXIMO));
            case ATAQUE_DE_MAGIA, CD_DE_MAGIA, INICIATIVA, PROFICIENCIA, PV_POR_NIVEL -> juntar(semAlvo(), soma(BONUS_MAXIMO));
            case CA_BASE -> juntar(semAlvo(), valor == null || valor < 10 || valor > 20
                    ? "A CA sem armadura vai de 10 a 20" : null);
            case ATRIBUTO_MINIMO -> juntar(alvoEm(Atributo.class, "um atributo"),
                    valor == null || valor < 1 || valor > Modificadores.VALOR_MAXIMO
                            ? "O valor do atributo vai de 1 a " + Modificadores.VALOR_MAXIMO : null);
            case PV -> juntar(semAlvo(), soma(PV_MAXIMO));
            case DESLOCAMENTO -> juntar(semAlvo(), soma(DESLOCAMENTO_MAXIMO));
            case ATRIBUTO, ATRIBUTO_ATE_24 -> juntar(alvoEm(Atributo.class, "um atributo"), soma(BONUS_MAXIMO));
            case PERICIA -> juntar(alvo == null ? null : alvoEm(Pericia.class, "uma perícia"), soma(BONUS_MAXIMO));
            case SALVAGUARDA -> juntar(alvo == null ? null : alvoEm(Atributo.class, "um atributo"), soma(BONUS_MAXIMO));
            case PROFICIENCIA_EM_PERICIA -> juntar(alvoEm(Pericia.class, "uma perícia"), semValor());
            case PROFICIENCIA_EM_SALVAGUARDA, MEIA_PROFICIENCIA -> juntar(
                    alvo == null ? null : alvoEm(Atributo.class, "um atributo"), semValor());
            case SALVAGUARDAS_COM_ATRIBUTO -> juntar(alvoEm(Atributo.class, "um atributo"), semValor());
            case CRITICO -> juntar(semAlvo(), valor == null || valor < 15 || valor > 19
                    ? "O crítico pode começar do 15 ao 19" : null);
            case MODIFICADOR_NA_SEGUNDA_MAO -> juntar(semAlvo(), semValor());
            case RESISTENCIA -> juntar(alvoEm(TipoDeDano.class, "um tipo de dano"), semValor());
            case MAGIA_CONCEDIDA -> juntar(alvo == null ? "Escolha a magia concedida" : null, semValor());
            case USOS_POR_DESCANSO -> juntar(alvoEm(DescansoQueDevolve.class, "o descanso (curto ou longo)"),
                    valor == null || valor < 1 || valor > USOS_MAXIMOS
                            ? "Os usos por descanso vão de 1 a " + USOS_MAXIMOS : null);
        };
    }

    /** Em quais armas um bônus de ataque ou de dano vale. */
    public enum GrupoDeArmas {
        CORPO_A_CORPO,
        A_DISTANCIA,
        ARCOS,
        /** Ataques corpo a corpo que usam a Força, até o desarmado (Fúria). */
        CORPO_A_CORPO_COM_FORCA,
        /** Arma corpo a corpo segurada com uma mão só (Duelo). */
        UMA_MAO
    }

    /** Qual descanso devolve os usos. */
    public enum DescansoQueDevolve { CURTO, LONGO }

    private String semAlvo() {
        return alvo == null ? null : "O efeito " + tipo + " não tem alvo";
    }

    private String semValor() {
        return valor == null ? null : "O efeito " + tipo + " não tem valor";
    }

    private String soma(int maximo) {
        return valor == null || valor == 0 || Math.abs(valor) > maximo
                ? "O valor do efeito " + tipo + " vai de -" + maximo + " a +" + maximo + ", sem o zero" : null;
    }

    private <E extends Enum<E>> String alvoEm(Class<E> opcoes, String oQue) {
        for (E opcao : opcoes.getEnumConstants()) {
            if (opcao.name().equals(alvo)) {
                return null;
            }
        }
        return "No efeito " + tipo + ", escolha " + oQue;
    }

    private static List<String> juntar(String... talvez) {
        List<String> erros = new ArrayList<>();
        for (String erro : talvez) {
            if (erro != null) {
                erros.add(erro);
            }
        }
        return erros;
    }
}
