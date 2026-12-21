package br.com.flyrpg.agenda;

import br.com.flyrpg.agenda.dto.AgendaDto;
import br.com.flyrpg.agenda.dto.PedidoDeAgenda;
import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** A agenda de uma campanha. */
@RestController
@RequestMapping("/api/campanhas/{campanhaId}/agenda")
public class AgendaController {

    private final AgendaService agenda;

    public AgendaController(AgendaService agenda) {
        this.agenda = agenda;
    }

    @GetMapping
    public AgendaDto ver(UsuarioLogado eu, @PathVariable long campanhaId) {
        return agenda.ver(campanhaId, eu.id());
    }

    /** Substitui os horários de quem pede. */
    @PutMapping
    public AgendaDto marcar(UsuarioLogado eu, @PathVariable long campanhaId,
                            @Valid @RequestBody PedidoDeAgenda pedido) {
        return agenda.marcar(campanhaId, eu.id(), pedido);
    }
}
