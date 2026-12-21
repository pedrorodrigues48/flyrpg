package br.com.flyrpg.wiki;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Membro;
import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.wiki.dto.EntradaDto;
import br.com.flyrpg.wiki.dto.PedidoDeEntrada;
import java.util.Comparator;
import java.util.List;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** A wiki da campanha: todos leem o que foi revelado, só o mestre escreve. */
@Service
public class WikiService {

    /** Por tipo; na linha do tempo, pela ordem; o resto, alfabético. */
    private static final Comparator<Entrada> ORDEM = Comparator
            .comparing(Entrada::getTipo)
            .thenComparing(Entrada::getOrdem, Comparator.nullsLast(Comparator.naturalOrder()))
            .thenComparing(Entrada::getTitulo, String.CASE_INSENSITIVE_ORDER);

    private final EntradaRepository entradas;
    private final CampanhaService campanhas;
    private final ApplicationEventPublisher eventos;

    public WikiService(EntradaRepository entradas, CampanhaService campanhas, ApplicationEventPublisher eventos) {
        this.entradas = entradas;
        this.campanhas = campanhas;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public List<EntradaDto> listar(long campanhaId, long usuarioId) {
        Membro eu = campanhas.membroDe(campanhaId, usuarioId);
        return entradas.findByCampanhaId(campanhaId).stream()
                .filter(e -> eu.ehMestre() || e.isRevelada())
                .sorted(ORDEM)
                .map(e -> EntradaDto.de(e, eu.ehMestre()))
                .toList();
    }

    @Transactional
    public EntradaDto criar(long campanhaId, long usuarioId, PedidoDeEntrada pedido) {
        campanhas.doMestre(campanhaId, usuarioId);
        Entrada entrada = entradas.save(new Entrada(campanhaId, pedido));
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "wiki"));
        return EntradaDto.de(entrada, true);
    }

    @Transactional
    public EntradaDto editar(long campanhaId, long entradaId, long usuarioId, PedidoDeEntrada pedido) {
        campanhas.doMestre(campanhaId, usuarioId);
        Entrada entrada = daCampanha(campanhaId, entradaId);
        entrada.reescrever(pedido);
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "wiki"));
        return EntradaDto.de(entrada, true);
    }

    @Transactional
    public void apagar(long campanhaId, long entradaId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId);
        entradas.delete(daCampanha(campanhaId, entradaId));
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "wiki"));
    }

    private Entrada daCampanha(long campanhaId, long entradaId) {
        return entradas.findByIdAndCampanhaId(entradaId, campanhaId)
                .orElseThrow(() -> new NaoEncontradoException("Entrada não encontrada"));
    }
}
