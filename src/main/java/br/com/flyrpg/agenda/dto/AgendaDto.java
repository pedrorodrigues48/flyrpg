package br.com.flyrpg.agenda.dto;

import java.util.List;

/**
 * @param meus            os horários de quem está olhando
 * @param celulas         só os horários em que alguém pode; o resto está vazio
 * @param totalDeMembros  quantas pessoas a mesa tem (mestre e jogadores)
 * @param melhores        os horários em que mais gente pode (vazio se ninguém marcou nada)
 */
public record AgendaDto(List<Horario> meus, List<Celula> celulas, int totalDeMembros, List<Horario> melhores) {

    /** @param todos todo mundo da mesa pode neste horário */
    public record Celula(Horario horario, List<String> quem, boolean todos) {
    }
}
