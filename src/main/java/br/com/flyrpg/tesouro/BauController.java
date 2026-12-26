package br.com.flyrpg.tesouro;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.tesouro.dto.BauDto;
import br.com.flyrpg.tesouro.dto.PedidoDoBau;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** O baú do grupo. "colocar", "tirar" e "dividir" são do mestre; "guardar" e "pegar", do personagem de quem pede. */
@RestController
@RequestMapping("/api/campanhas/{campanhaId}/bau")
public class BauController {

    private final BauService bau;

    public BauController(BauService bau) {
        this.bau = bau;
    }

    @GetMapping
    public BauDto ver(UsuarioLogado eu, @PathVariable long campanhaId) {
        return bau.ver(campanhaId, eu.id());
    }

    @PostMapping("/colocar")
    public BauDto colocar(UsuarioLogado eu, @PathVariable long campanhaId, @Valid @RequestBody PedidoDoBau pedido) {
        return bau.colocar(campanhaId, eu.id(), pedido);
    }

    @PostMapping("/tirar")
    public BauDto tirar(UsuarioLogado eu, @PathVariable long campanhaId, @Valid @RequestBody PedidoDoBau pedido) {
        return bau.tirar(campanhaId, eu.id(), pedido);
    }

    @PostMapping("/dividir")
    public BauDto dividir(UsuarioLogado eu, @PathVariable long campanhaId) {
        return bau.dividir(campanhaId, eu.id());
    }

    @PostMapping("/guardar")
    public BauDto guardar(UsuarioLogado eu, @PathVariable long campanhaId, @Valid @RequestBody PedidoDoBau pedido) {
        return bau.guardar(campanhaId, eu.id(), pedido);
    }

    @PostMapping("/pegar")
    public BauDto pegar(UsuarioLogado eu, @PathVariable long campanhaId, @Valid @RequestBody PedidoDoBau pedido) {
        return bau.pegar(campanhaId, eu.id(), pedido);
    }
}
