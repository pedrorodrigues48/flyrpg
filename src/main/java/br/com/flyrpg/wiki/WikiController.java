package br.com.flyrpg.wiki;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.wiki.dto.EntradaDto;
import br.com.flyrpg.wiki.dto.PedidoDeEntrada;
import jakarta.validation.Valid;
import java.util.List;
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

/** A wiki de uma campanha. */
@RestController
@RequestMapping("/api/campanhas/{campanhaId}/wiki")
public class WikiController {

    private final WikiService wiki;

    public WikiController(WikiService wiki) {
        this.wiki = wiki;
    }

    @GetMapping
    public List<EntradaDto> listar(UsuarioLogado eu, @PathVariable long campanhaId) {
        return wiki.listar(campanhaId, eu.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntradaDto criar(UsuarioLogado eu, @PathVariable long campanhaId, @Valid @RequestBody PedidoDeEntrada pedido) {
        return wiki.criar(campanhaId, eu.id(), pedido);
    }

    @PutMapping("/{entradaId}")
    public EntradaDto editar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long entradaId,
                             @Valid @RequestBody PedidoDeEntrada pedido) {
        return wiki.editar(campanhaId, entradaId, eu.id(), pedido);
    }

    @DeleteMapping("/{entradaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long entradaId) {
        wiki.apagar(campanhaId, entradaId, eu.id());
    }
}
