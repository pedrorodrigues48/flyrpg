package br.com.flyrpg.ataque;

import br.com.flyrpg.ataque.dto.AtaqueRoladoDto;
import br.com.flyrpg.ataque.dto.AtaquesDto;
import br.com.flyrpg.ataque.dto.PedidoDeAtaque;
import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Os ataques da ficha: as armas do inventário e o golpe desarmado, já com as contas feitas. */
@RestController
@RequestMapping("/api/personagens/{id}/ataques")
public class AtaqueController {

    private final AtaqueService ataques;

    public AtaqueController(AtaqueService ataques) {
        this.ataques = ataques;
    }

    @GetMapping
    public AtaquesDto ver(UsuarioLogado eu, @PathVariable long id) {
        return ataques.ver(id, eu.id());
    }

    /** Rola o ataque e o dano de uma vez. Com 20 natural, o dano já sai de crítico; com 1, não há dano. */
    @PostMapping("/{codigo}/rolagens")
    @ResponseStatus(HttpStatus.CREATED)
    public AtaqueRoladoDto rolar(UsuarioLogado eu, @PathVariable long id, @PathVariable String codigo,
                                 @Valid @RequestBody PedidoDeAtaque pedido) {
        return ataques.rolar(id, eu.id(), codigo, pedido);
    }
}
