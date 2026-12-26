package br.com.flyrpg.saber;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.saber.dto.PedidoDeSaberes;
import br.com.flyrpg.saber.dto.SaberesDto;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Idiomas e ferramentas do personagem. */
@RestController
@RequestMapping("/api/personagens/{id}/saberes")
public class SaberController {

    private final SaberService saberes;

    public SaberController(SaberService saberes) {
        this.saberes = saberes;
    }

    @GetMapping
    public SaberesDto ver(UsuarioLogado eu, @PathVariable long id) {
        return saberes.ver(id, eu.id());
    }

    /** Troca o que a pessoa escolheu. O que veio da raça, do antecedente e da classe fica. */
    @PutMapping
    public SaberesDto escolher(UsuarioLogado eu, @PathVariable long id, @Valid @RequestBody PedidoDeSaberes pedido) {
        return saberes.escolher(id, eu.id(), pedido);
    }
}
