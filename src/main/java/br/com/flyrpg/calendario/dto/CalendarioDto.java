package br.com.flyrpg.calendario.dto;

import br.com.flyrpg.calendario.CalendarioDoMundo.Data;
import br.com.flyrpg.calendario.CalendarioDoMundo.Mes;
import java.util.List;

/**
 * @param montado     falso quando o mestre ainda não montou: os meses e a semana são só uma sugestão
 * @param hojeEscrito "Terça, 3 de Degelo de 1021"
 * @param vendo       o mês que está na tela
 * @param notas       deste mês; o jogador só recebe as reveladas
 */
public record CalendarioDto(boolean montado, List<Mes> meses, List<String> semana, Data hoje, String hojeEscrito,
                            Pagina vendo, List<NotaDto> notas) {

    /**
     * @param comecaEm em que dia da semana cai o dia 1, a partir de 0; −1 sem semana
     * @param anterior null no primeiro mês do ano 1
     */
    public record Pagina(int ano, int mes, String nome, int dias, int comecaEm, Data anterior, Data proximo) {
    }

    public record NotaDto(Long id, Data data, String texto, boolean revelada) {
    }
}
