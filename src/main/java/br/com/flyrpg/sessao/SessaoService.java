package br.com.flyrpg.sessao;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Membro;
import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.sessao.dto.PedidoDeSessao;
import br.com.flyrpg.sessao.dto.SessaoDto;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Agenda e registro das sessões. Todos da campanha leem; só o mestre escreve. */
@Service
public class SessaoService {

    /** As agendadas mais novas primeiro; as sem data vão depois, da mais recente para a mais antiga. */
    private static final Comparator<Sessao> ORDEM = Comparator
            .comparing(Sessao::getAgendadaPara, Comparator.nullsLast(Comparator.<Instant>reverseOrder()))
            .thenComparing(Sessao::getId, Comparator.reverseOrder());

    private final SessaoRepository sessoes;
    private final CampanhaService campanhas;
    private final ApplicationEventPublisher eventos;

    public SessaoService(SessaoRepository sessoes, CampanhaService campanhas, ApplicationEventPublisher eventos) {
        this.sessoes = sessoes;
        this.campanhas = campanhas;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public List<SessaoDto> listar(long campanhaId, long usuarioId) {
        Membro eu = campanhas.membroDe(campanhaId, usuarioId);
        return sessoes.findByCampanhaId(campanhaId).stream().sorted(ORDEM)
                .map(s -> SessaoDto.de(s, eu.ehMestre())).toList();
    }

    @Transactional
    public SessaoDto criar(long campanhaId, long usuarioId, PedidoDeSessao pedido) {
        campanhas.doMestre(campanhaId, usuarioId);
        Sessao sessao = sessoes.save(new Sessao(campanhaId, pedido.titulo(), pedido.agendadaPara(),
                pedido.resumo(), pedido.notasDoMestre()));
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "sessao"));
        return SessaoDto.de(sessao, true);
    }

    @Transactional
    public SessaoDto editar(long campanhaId, long sessaoId, long usuarioId, PedidoDeSessao pedido) {
        campanhas.doMestre(campanhaId, usuarioId);
        Sessao sessao = daCampanha(campanhaId, sessaoId);
        sessao.reescrever(pedido.titulo(), pedido.agendadaPara(), pedido.resumo(), pedido.notasDoMestre());
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "sessao"));
        return SessaoDto.de(sessao, true);
    }

    @Transactional
    public void apagar(long campanhaId, long sessaoId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId);
        sessoes.delete(daCampanha(campanhaId, sessaoId));
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "sessao"));
    }

    private Sessao daCampanha(long campanhaId, long sessaoId) {
        return sessoes.findByIdAndCampanhaId(sessaoId, campanhaId)
                .orElseThrow(() -> new NaoEncontradoException("Sessão não encontrada"));
    }
}
