package br.com.flyrpg.calendario;

import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import java.util.List;

/**
 * As contas de um calendário inventado: meses de qualquer tamanho e semana de quantos dias o mundo tiver.
 * O dia 1 do mês 1 do ano 1 cai no primeiro dia da semana. Não há ano bissexto.
 *
 * @param semana os nomes dos dias; vazia quando o mundo não tem semana
 */
public record CalendarioDoMundo(List<Mes> meses, List<String> semana) {

    private static final int MESES_NO_MAXIMO = 24;
    private static final int DIAS_NO_MAXIMO = 100;
    private static final int SEMANA_NO_MAXIMO = 14;
    private static final int LETRAS_NO_MAXIMO = 40;
    public static final int ANO_MAXIMO = 99_999;

    public record Mes(String nome, int dias) {

        public Mes {
            nome = nome == null ? "" : nome.strip();
        }
    }

    public record Data(int ano, int mes, int dia) {
    }

    public CalendarioDoMundo {
        meses = meses == null ? List.of() : List.copyOf(meses);
        semana = semana == null ? List.of() : semana.stream().map(d -> d == null ? "" : d.strip()).toList();
        exigir(!meses.isEmpty() && meses.size() <= MESES_NO_MAXIMO, "O ano tem de 1 a " + MESES_NO_MAXIMO + " meses");
        exigir(semana.size() <= SEMANA_NO_MAXIMO, "A semana tem até " + SEMANA_NO_MAXIMO + " dias");
        for (Mes mes : meses) {
            exigir(nomeVale(mes.nome()), "Todo mês precisa de um nome, com até " + LETRAS_NO_MAXIMO + " letras");
            exigir(mes.dias() >= 1 && mes.dias() <= DIAS_NO_MAXIMO, mes.nome() + ": o mês tem de 1 a " + DIAS_NO_MAXIMO + " dias");
        }
        exigir(semana.stream().allMatch(CalendarioDoMundo::nomeVale),
                "Todo dia da semana precisa de um nome, com até " + LETRAS_NO_MAXIMO + " letras");
    }

    public int diasDoAno() {
        return meses.stream().mapToInt(Mes::dias).sum();
    }

    public Data conferir(Data data) {
        exigir(data.ano() >= 1 && data.ano() <= ANO_MAXIMO, "O ano vai de 1 a " + ANO_MAXIMO);
        exigir(data.mes() >= 1 && data.mes() <= meses.size(), "Esse mês não existe no calendário");
        Mes mes = meses.get(data.mes() - 1);
        exigir(data.dia() >= 1 && data.dia() <= mes.dias(), mes.nome() + " tem " + mes.dias() + " dias");
        return data;
    }

    /** Uma data guardada antes de o mestre encurtar o calendário vai para o dia mais próximo que ainda existe. */
    public Data encaixar(Data data) {
        int mes = Math.clamp(data.mes(), 1, meses.size());
        int ultimo = meses.get(mes - 1).dias();
        return new Data(data.ano(), mes, mes < data.mes() ? ultimo : Math.clamp(data.dia(), 1, ultimo));
    }

    /** @param dias quantos passam; negativo volta no tempo */
    public Data avancar(Data data, int dias) {
        long corridos = corridos(data) + dias;
        exigir(corridos >= 0, "O calendário começa no ano 1");
        long ano = corridos / diasDoAno() + 1;
        exigir(ano <= ANO_MAXIMO, "O ano vai de 1 a " + ANO_MAXIMO);
        int resto = (int) (corridos % diasDoAno());
        int mes = 0;
        while (resto >= meses.get(mes).dias()) {
            resto -= meses.get(mes).dias();
            mes++;
        }
        return new Data((int) ano, mes + 1, resto + 1);
    }

    /** Começa em 0; −1 quando o mundo não tem semana. */
    public int diaDaSemana(Data data) {
        return semana.isEmpty() ? -1 : (int) (corridos(data) % semana.size());
    }

    /** "Terça, 3 de Degelo de 1021". */
    public String escrever(Data data) {
        String dia = data.dia() + " de " + meses.get(data.mes() - 1).nome() + " de " + data.ano();
        return semana.isEmpty() ? dia : semana.get(diaDaSemana(data)) + ", " + dia;
    }

    /** Quantos dias inteiros se passaram desde o começo do ano 1. */
    private long corridos(Data data) {
        long dias = (long) (data.ano() - 1) * diasDoAno() + data.dia() - 1;
        for (int i = 0; i < data.mes() - 1; i++) {
            dias += meses.get(i).dias();
        }
        return dias;
    }

    private static boolean nomeVale(String nome) {
        return !nome.isBlank() && nome.length() <= LETRAS_NO_MAXIMO;
    }

    private static void exigir(boolean vale, String erro) {
        if (!vale) {
            throw new RegraVioladaException(List.of(erro));
        }
    }
}
