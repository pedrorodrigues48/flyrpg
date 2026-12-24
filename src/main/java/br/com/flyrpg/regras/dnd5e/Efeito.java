package br.com.flyrpg.regras.dnd5e;

import java.util.ArrayList;
import java.util.List;

/**
 * Um efeito escolhido na lista fechada, ex.: ATRIBUTO / FORCA / +2.
 *
 * @param alvo  o que o efeito muda, quando o tipo pede um (ver TipoDeEfeito); senão, null
 * @param valor quanto soma ou quantos usos; null em RESISTENCIA e MAGIA_CONCEDIDA
 */
public record Efeito(TipoDeEfeito tipo, String alvo, Integer valor) {

    public static final int MAXIMO_POR_CONTEUDO = 20;

    private static final int BONUS_MAXIMO = 10;
    private static final int PV_MAXIMO = 500;
    private static final int DESLOCAMENTO_MAXIMO = 120;
    private static final int USOS_MAXIMOS = 20;

    public Efeito {
        alvo = alvo == null || alvo.isBlank() ? null : alvo.strip();
    }

    /** O que está errado neste efeito, em português; vazio se está certo. */
    public List<String> erros() {
        if (tipo == null) {
            return List.of("Escolha o tipo do efeito");
        }
        return switch (tipo) {
            case CA, ATAQUE, DANO -> juntar(semAlvo(), soma(BONUS_MAXIMO));
            case PV -> juntar(semAlvo(), soma(PV_MAXIMO));
            case DESLOCAMENTO -> juntar(semAlvo(), soma(DESLOCAMENTO_MAXIMO));
            case ATRIBUTO -> juntar(alvoEm(Atributo.class, "um atributo"), soma(BONUS_MAXIMO));
            case PERICIA -> juntar(alvoEm(Pericia.class, "uma perícia"), soma(BONUS_MAXIMO));
            case SALVAGUARDA -> juntar(alvo == null ? null : alvoEm(Atributo.class, "um atributo"), soma(BONUS_MAXIMO));
            case RESISTENCIA -> juntar(alvoEm(TipoDeDano.class, "um tipo de dano"), semValor());
            case MAGIA_CONCEDIDA -> juntar(alvo == null ? "Escolha a magia concedida" : null, semValor());
            case USOS_POR_DESCANSO -> juntar(alvoEm(DescansoQueDevolve.class, "o descanso (curto ou longo)"),
                    valor == null || valor < 1 || valor > USOS_MAXIMOS
                            ? "Os usos por descanso vão de 1 a " + USOS_MAXIMOS : null);
        };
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
