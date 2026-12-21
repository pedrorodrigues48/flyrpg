package br.com.flyrpg.agenda;

import br.com.flyrpg.agenda.dto.AgendaDto;
import br.com.flyrpg.agenda.dto.Horario;
import br.com.flyrpg.agenda.dto.PedidoDeAgenda;
import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Membro;
import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.conta.Usuario;
import br.com.flyrpg.conta.UsuarioRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** A agenda da mesa: cada um marca os próprios horários e todos veem o resumo do grupo. */
@Service
public class AgendaService {

    private final DisponibilidadeRepository disponibilidades;
    private final CampanhaService campanhas;
    private final UsuarioRepository usuarios;
    private final ApplicationEventPublisher eventos;

    public AgendaService(DisponibilidadeRepository disponibilidades, CampanhaService campanhas,
                         UsuarioRepository usuarios, ApplicationEventPublisher eventos) {
        this.disponibilidades = disponibilidades;
        this.campanhas = campanhas;
        this.usuarios = usuarios;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public AgendaDto ver(long campanhaId, long usuarioId) {
        campanhas.membroDe(campanhaId, usuarioId);
        return resumo(campanhaId, usuarioId);
    }

    /** Troca tudo o que a pessoa tinha marcado pelo que ela enviou. */
    @Transactional
    public AgendaDto marcar(long campanhaId, long usuarioId, PedidoDeAgenda pedido) {
        campanhas.membroDe(campanhaId, usuarioId);
        disponibilidades.deleteByCampanhaIdAndUsuarioId(campanhaId, usuarioId);
        disponibilidades.flush();
        pedido.horarios().stream().distinct()
                .forEach(h -> disponibilidades.save(new Disponibilidade(campanhaId, usuarioId, h.dia(), h.periodo())));
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "agenda"));
        return resumo(campanhaId, usuarioId);
    }

    private AgendaDto resumo(long campanhaId, long euId) {
        List<Long> ids = campanhas.membrosDaMesa(campanhaId).stream().map(Membro::getUsuarioId).toList();
        Map<Long, String> nomes = new LinkedHashMap<>();
        usuarios.findAllById(ids).forEach((Usuario u) -> nomes.put(u.getId(), u.getNome()));
        Map<Long, List<Horario>> marcados = disponibilidades.findByCampanhaId(campanhaId).stream()
                .collect(Collectors.groupingBy(Disponibilidade::getUsuarioId,
                        Collectors.mapping(d -> new Horario(d.getDia(), d.getPeriodo()), Collectors.toList())));
        return ResumoDaAgenda.calcular(nomes, marcados, euId);
    }
}
