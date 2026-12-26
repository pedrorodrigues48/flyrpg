package br.com.flyrpg.loja;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.loja.dto.LojasDto;
import br.com.flyrpg.loja.dto.PedidoDeCompra;
import br.com.flyrpg.loja.dto.PedidoDeGrupo;
import br.com.flyrpg.loja.dto.PedidoDeLoja;
import br.com.flyrpg.loja.dto.PedidoDePrateleira;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** As lojas da campanha. Toda mudança devolve a lista inteira, já do jeito que a pessoa pode ver. */
@RestController
@RequestMapping("/api/campanhas/{campanhaId}/lojas")
public class LojaController {

    private final LojaService lojas;

    public LojaController(LojaService lojas) {
        this.lojas = lojas;
    }

    @GetMapping
    public LojasDto ver(UsuarioLogado eu, @PathVariable long campanhaId) {
        return lojas.ver(campanhaId, eu.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LojasDto criar(UsuarioLogado eu, @PathVariable long campanhaId, @Valid @RequestBody PedidoDeLoja pedido) {
        return lojas.criar(campanhaId, eu.id(), pedido);
    }

    @PutMapping("/{lojaId}")
    public LojasDto editar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long lojaId,
                           @Valid @RequestBody PedidoDeLoja pedido) {
        return lojas.editar(campanhaId, lojaId, eu.id(), pedido);
    }

    @DeleteMapping("/{lojaId}")
    public LojasDto apagar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long lojaId) {
        return lojas.apagar(campanhaId, lojaId, eu.id());
    }

    @PutMapping("/{lojaId}/itens")
    public LojasDto porItem(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long lojaId,
                            @Valid @RequestBody PedidoDePrateleira pedido) {
        return lojas.porItem(campanhaId, lojaId, eu.id(), pedido);
    }

    @PostMapping("/{lojaId}/itens/grupo")
    public LojasDto porGrupo(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long lojaId,
                             @Valid @RequestBody PedidoDeGrupo pedido) {
        return lojas.porGrupo(campanhaId, lojaId, eu.id(), pedido.grupo());
    }

    @DeleteMapping("/{lojaId}/itens/{itemId}")
    public LojasDto tirarItem(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long lojaId,
                              @PathVariable long itemId) {
        return lojas.tirarItem(campanhaId, lojaId, itemId, eu.id());
    }

    @PostMapping("/{lojaId}/compras")
    public LojasDto comprar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long lojaId,
                            @Valid @RequestBody PedidoDeCompra pedido) {
        return lojas.comprar(campanhaId, lojaId, eu.id(), pedido);
    }

    @PostMapping("/{lojaId}/vendas")
    public LojasDto vender(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long lojaId,
                           @Valid @RequestBody PedidoDeCompra pedido) {
        return lojas.vender(campanhaId, lojaId, eu.id(), pedido);
    }
}
