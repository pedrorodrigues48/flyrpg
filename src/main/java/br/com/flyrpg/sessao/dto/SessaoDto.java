package br.com.flyrpg.sessao.dto;

import br.com.flyrpg.sessao.Sessao;
import java.time.Instant;

/** @param notasDoMestre só o mestre recebe; para os jogadores vem null */
public record SessaoDto(Long id, String titulo, Instant agendadaPara, String resumo, String notasDoMestre,
                        Instant atualizadoEm) {

    public static SessaoDto de(Sessao sessao, boolean souMestre) {
        return new SessaoDto(sessao.getId(), sessao.getTitulo(), sessao.getAgendadaPara(), sessao.getResumo(),
                souMestre ? sessao.getNotasDoMestre() : null, sessao.getAtualizadoEm());
    }
}
