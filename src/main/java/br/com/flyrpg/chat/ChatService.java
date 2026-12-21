package br.com.flyrpg.chat;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.chat.dto.MensagemDto;
import br.com.flyrpg.chat.dto.PedidoDeMensagem;
import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.conta.Usuario;
import br.com.flyrpg.conta.UsuarioRepository;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** O chat da mesa: todos da campanha leem e escrevem. */
@Service
public class ChatService {

    static final int MENSAGENS_NA_TELA = 100;

    private final MensagemRepository mensagens;
    private final CampanhaService campanhas;
    private final UsuarioRepository usuarios;
    private final ApplicationEventPublisher eventos;

    public ChatService(MensagemRepository mensagens, CampanhaService campanhas, UsuarioRepository usuarios,
                       ApplicationEventPublisher eventos) {
        this.mensagens = mensagens;
        this.campanhas = campanhas;
        this.usuarios = usuarios;
        this.eventos = eventos;
    }

    /** As últimas mensagens, da mais antiga para a mais nova, como se lê um chat. */
    @Transactional(readOnly = true)
    public List<MensagemDto> listar(long campanhaId, long usuarioId) {
        campanhas.membroDe(campanhaId, usuarioId);
        List<Mensagem> lista = mensagens.findByCampanhaIdOrderByIdDesc(campanhaId, Limit.of(MENSAGENS_NA_TELA));
        Map<Long, String> nomes = usuarios.findAllById(lista.stream().map(Mensagem::getUsuarioId).distinct().toList())
                .stream().collect(Collectors.toMap(Usuario::getId, Usuario::getNome));
        List<MensagemDto> resposta = lista.stream()
                .map(m -> new MensagemDto(m.getId(), nomes.getOrDefault(m.getUsuarioId(), "?"),
                        m.getUsuarioId() == usuarioId, m.getTexto(), m.getCriadoEm()))
                .collect(Collectors.toList());
        Collections.reverse(resposta);
        return resposta;
    }

    @Transactional
    public MensagemDto enviar(long campanhaId, long usuarioId, PedidoDeMensagem pedido) {
        campanhas.membroDe(campanhaId, usuarioId);
        Mensagem salva = mensagens.save(new Mensagem(campanhaId, usuarioId, pedido.texto()));
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "chat"));
        String nome = usuarios.findById(usuarioId).map(Usuario::getNome).orElse("?");
        return new MensagemDto(salva.getId(), nome, true, salva.getTexto(), salva.getCriadoEm());
    }
}
