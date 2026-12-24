package br.com.flyrpg.calendario;

import br.com.flyrpg.calendario.CalendarioDoMundo.Data;
import br.com.flyrpg.calendario.CalendarioDoMundo.Mes;
import br.com.flyrpg.calendario.dto.CalendarioDto;
import br.com.flyrpg.calendario.dto.PedidoDeCalendario;
import br.com.flyrpg.calendario.dto.PedidoDeNota;
import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Membro;
import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.comum.NaoEncontradoException;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** O calendário do mundo: o mestre monta, passa os dias e anota; a mesa vê a data e o que foi revelado. */
@Service
public class CalendarioService {

    /** Uma sugestão para o mestre trocar os nomes, em vez de começar do nada. */
    private static final CalendarioDoMundo SUGESTAO = new CalendarioDoMundo(List.of(
            new Mes("Janeiro", 31), new Mes("Fevereiro", 28), new Mes("Março", 31), new Mes("Abril", 30),
            new Mes("Maio", 31), new Mes("Junho", 30), new Mes("Julho", 31), new Mes("Agosto", 31),
            new Mes("Setembro", 30), new Mes("Outubro", 31), new Mes("Novembro", 30), new Mes("Dezembro", 31)),
            List.of("Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado", "Domingo"));

    private final CalendarioRepository calendarios;
    private final NotaRepository notas;
    private final CampanhaService campanhas;
    private final ApplicationEventPublisher eventos;

    public CalendarioService(CalendarioRepository calendarios, NotaRepository notas, CampanhaService campanhas,
                             ApplicationEventPublisher eventos) {
        this.calendarios = calendarios;
        this.notas = notas;
        this.campanhas = campanhas;
        this.eventos = eventos;
    }

    /** @param ano e mes o mês que a pessoa quer ver; null para o de hoje no mundo */
    @Transactional(readOnly = true)
    public CalendarioDto ver(long campanhaId, long usuarioId, Integer ano, Integer mes) {
        Membro eu = campanhas.membroDe(campanhaId, usuarioId);
        Calendario calendario = calendarios.findById(campanhaId).orElse(null);
        CalendarioDoMundo mundo = calendario == null ? SUGESTAO : calendario.mundo();
        Data hoje = calendario == null ? new Data(1, 1, 1) : calendario.hoje();
        Data vendo = ano == null || mes == null ? new Data(hoje.ano(), hoje.mes(), 1) : mundo.conferir(new Data(ano, mes, 1));
        Mes doMes = mundo.meses().get(vendo.mes() - 1);
        boolean primeiro = vendo.ano() == 1 && vendo.mes() == 1;
        boolean ultimo = vendo.ano() == CalendarioDoMundo.ANO_MAXIMO && vendo.mes() == mundo.meses().size();
        Data anterior = primeiro ? null : mundo.avancar(vendo, -1);
        var pagina = new CalendarioDto.Pagina(vendo.ano(), vendo.mes(), doMes.nome(), doMes.dias(), mundo.diaDaSemana(vendo),
                anterior == null ? null : new Data(anterior.ano(), anterior.mes(), 1),
                ultimo ? null : mundo.avancar(vendo, doMes.dias()));
        List<CalendarioDto.NotaDto> doMesNotas = notas.findByCampanhaIdOrderByAnoAscMesAscDiaAscIdAsc(campanhaId).stream()
                .filter(n -> eu.ehMestre() || n.isRevelada())
                .map(n -> new CalendarioDto.NotaDto(n.getId(), mundo.encaixar(n.data()), n.getTexto(), n.isRevelada()))
                .filter(n -> n.data().ano() == vendo.ano() && n.data().mes() == vendo.mes()).toList();
        return new CalendarioDto(calendario != null, mundo.meses(), mundo.semana(), hoje, mundo.escrever(hoje), pagina, doMesNotas);
    }

    @Transactional
    public CalendarioDto montar(long campanhaId, long usuarioId, PedidoDeCalendario pedido) {
        campanhas.doMestre(campanhaId, usuarioId);
        CalendarioDoMundo mundo = new CalendarioDoMundo(pedido.meses(), pedido.semana());
        Calendario calendario = calendarios.findById(campanhaId).orElse(null);
        if (calendario == null) {
            calendarios.save(new Calendario(campanhaId, mundo, pedido.hoje()));
        } else {
            calendario.montar(mundo, pedido.hoje());
        }
        return avisar(campanhaId, usuarioId);
    }

    @Transactional
    public CalendarioDto avancar(long campanhaId, long usuarioId, int dias) {
        Calendario calendario = doMestre(campanhaId, usuarioId);
        calendario.irPara(calendario.mundo().avancar(calendario.hoje(), dias));
        return avisar(campanhaId, usuarioId);
    }

    @Transactional
    public void anotar(long campanhaId, long usuarioId, PedidoDeNota pedido) {
        Data data = doMestre(campanhaId, usuarioId).mundo().conferir(pedido.data());
        notas.save(new Nota(campanhaId, data, pedido.texto().strip(), pedido.revelada()));
        avisar(campanhaId);
    }

    @Transactional
    public void mudarNota(long campanhaId, long notaId, long usuarioId, PedidoDeNota pedido) {
        Data data = doMestre(campanhaId, usuarioId).mundo().conferir(pedido.data());
        nota(campanhaId, notaId).reescrever(data, pedido.texto().strip(), pedido.revelada());
        avisar(campanhaId);
    }

    @Transactional
    public void apagarNota(long campanhaId, long notaId, long usuarioId) {
        doMestre(campanhaId, usuarioId);
        notas.delete(nota(campanhaId, notaId));
        avisar(campanhaId);
    }

    private Calendario doMestre(long campanhaId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId);
        return calendarios.findById(campanhaId)
                .orElseThrow(() -> new NaoEncontradoException("Monte o calendário primeiro"));
    }

    private Nota nota(long campanhaId, long notaId) {
        return notas.findByIdAndCampanhaId(notaId, campanhaId)
                .orElseThrow(() -> new NaoEncontradoException("Nota não encontrada"));
    }

    private CalendarioDto avisar(long campanhaId, long usuarioId) {
        avisar(campanhaId);
        return ver(campanhaId, usuarioId, null, null);
    }

    private void avisar(long campanhaId) {
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "calendario"));
    }
}
