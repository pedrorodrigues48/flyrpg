package br.com.flyrpg.campanha;

import br.com.flyrpg.campanha.dto.CampanhaDto;
import br.com.flyrpg.campanha.dto.ConviteDto;
import br.com.flyrpg.campanha.dto.PedidoDePersonagemNaMesa;
import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** O convite que o jogador recebe do mestre. */
@RestController
@RequestMapping("/api/convites/{codigo}")
public class ConviteController {

    private final CampanhaService campanhas;

    public ConviteController(CampanhaService campanhas) {
        this.campanhas = campanhas;
    }

    @GetMapping
    public ConviteDto ver(UsuarioLogado eu, @PathVariable String codigo) {
        return campanhas.verConvite(codigo, eu.id());
    }

    @PostMapping
    public CampanhaDto aceitar(UsuarioLogado eu, @PathVariable String codigo,
                               @RequestBody PedidoDePersonagemNaMesa pedido) {
        return campanhas.aceitarConvite(codigo, eu.id(), pedido.personagemId());
    }
}
