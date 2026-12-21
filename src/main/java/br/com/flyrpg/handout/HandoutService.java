package br.com.flyrpg.handout;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.handout.dto.HandoutDto;
import br.com.flyrpg.handout.dto.PedidoDeHandout;
import br.com.flyrpg.retrato.Imagem;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Os handouts do mestre. O jogador só enxerga o que já foi revelado; esconder tira da mesa de novo. */
@Service
public class HandoutService {

    private final HandoutRepository handouts;
    private final HandoutImagemRepository imagens;
    private final CampanhaService campanhas;
    private final ApplicationEventPublisher eventos;

    public HandoutService(HandoutRepository handouts, HandoutImagemRepository imagens, CampanhaService campanhas,
                          ApplicationEventPublisher eventos) {
        this.handouts = handouts;
        this.imagens = imagens;
        this.campanhas = campanhas;
        this.eventos = eventos;
    }

    @Transactional(readOnly = true)
    public List<HandoutDto> listar(long campanhaId, long usuarioId) {
        boolean souMestre = campanhas.membroDe(campanhaId, usuarioId).ehMestre();
        List<Handout> lista = handouts.findByCampanhaIdOrderByIdDesc(campanhaId).stream()
                .filter(h -> souMestre || h.isRevelado()).toList();
        Set<Long> comImagem = lista.isEmpty() ? Set.of()
                : imagens.quaisTem(lista.stream().map(Handout::getId).toList());
        return lista.stream().map(h -> HandoutDto.de(h, comImagem.contains(h.getId()))).toList();
    }

    @Transactional
    public HandoutDto criar(long campanhaId, long usuarioId, PedidoDeHandout pedido) {
        campanhas.doMestre(campanhaId, usuarioId);
        Handout novo = handouts.save(new Handout(campanhaId, pedido.titulo(), pedido.texto()));
        return HandoutDto.de(novo, false);
    }

    @Transactional
    public HandoutDto editar(long campanhaId, long handoutId, long usuarioId, PedidoDeHandout pedido) {
        campanhas.doMestre(campanhaId, usuarioId);
        Handout handout = daCampanha(campanhaId, handoutId);
        handout.reescrever(pedido.titulo(), pedido.texto());
        avisarSeRevelado(handout);
        return HandoutDto.de(handout, imagens.existsById(handoutId));
    }

    @Transactional
    public HandoutDto revelar(long campanhaId, long handoutId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId);
        Handout handout = daCampanha(campanhaId, handoutId);
        handout.revelar();
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "handout"));
        return HandoutDto.de(handout, imagens.existsById(handoutId));
    }

    @Transactional
    public HandoutDto esconder(long campanhaId, long handoutId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId);
        Handout handout = daCampanha(campanhaId, handoutId);
        handout.esconder();
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "handout"));
        return HandoutDto.de(handout, imagens.existsById(handoutId));
    }

    @Transactional
    public void apagar(long campanhaId, long handoutId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId);
        Handout handout = daCampanha(campanhaId, handoutId);
        handouts.delete(handout);
        avisarSeRevelado(handout);
    }

    @Transactional
    public void trocarImagem(long campanhaId, long handoutId, long usuarioId, byte[] arquivo) {
        campanhas.doMestre(campanhaId, usuarioId);
        Handout handout = daCampanha(campanhaId, handoutId);
        Imagem imagem = Imagem.de(arquivo);
        imagens.findById(handoutId).ifPresentOrElse(
                atual -> atual.trocar(imagem),
                () -> imagens.save(new HandoutImagem(handoutId, imagem)));
        avisarSeRevelado(handout);
    }

    @Transactional
    public void tirarImagem(long campanhaId, long handoutId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId);
        Handout handout = daCampanha(campanhaId, handoutId);
        imagens.deleteById(handoutId);
        avisarSeRevelado(handout);
    }

    /** Vazio se não tem imagem. O jogador não acha a imagem de um handout que ainda não foi revelado. */
    @Transactional(readOnly = true)
    public Optional<HandoutImagem> imagem(long campanhaId, long handoutId, long usuarioId) {
        boolean souMestre = campanhas.membroDe(campanhaId, usuarioId).ehMestre();
        Handout handout = daCampanha(campanhaId, handoutId);
        if (!souMestre && !handout.isRevelado()) {
            throw new NaoEncontradoException("Handout não encontrado");
        }
        return imagens.findById(handoutId);
    }

    /** Mexer num handout que a mesa já está vendo faz a mesa buscar de novo. */
    private void avisarSeRevelado(Handout handout) {
        if (handout.isRevelado()) {
            eventos.publishEvent(EventoDaMesa.de(handout.getCampanhaId(), "handout"));
        }
    }

    private Handout daCampanha(long campanhaId, long handoutId) {
        return handouts.findByIdAndCampanhaId(handoutId, campanhaId)
                .orElseThrow(() -> new NaoEncontradoException("Handout não encontrado"));
    }
}
