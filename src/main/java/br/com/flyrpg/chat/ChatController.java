package br.com.flyrpg.chat;

import br.com.flyrpg.chat.dto.MensagemDto;
import br.com.flyrpg.chat.dto.PedidoDeMensagem;
import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** O chat de uma campanha. */
@RestController
@RequestMapping("/api/campanhas/{campanhaId}/chat")
public class ChatController {

    private final ChatService chat;

    public ChatController(ChatService chat) {
        this.chat = chat;
    }

    @GetMapping
    public List<MensagemDto> listar(UsuarioLogado eu, @PathVariable long campanhaId) {
        return chat.listar(campanhaId, eu.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MensagemDto enviar(UsuarioLogado eu, @PathVariable long campanhaId,
                              @Valid @RequestBody PedidoDeMensagem pedido) {
        return chat.enviar(campanhaId, eu.id(), pedido);
    }
}
