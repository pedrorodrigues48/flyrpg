package br.com.flyrpg.handout;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.handout.dto.HandoutDto;
import br.com.flyrpg.handout.dto.PedidoDeHandout;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Os handouts de uma campanha. */
@RestController
@RequestMapping("/api/campanhas/{campanhaId}/handouts")
public class HandoutController {

    private final HandoutService handouts;

    public HandoutController(HandoutService handouts) {
        this.handouts = handouts;
    }

    @GetMapping
    public List<HandoutDto> listar(UsuarioLogado eu, @PathVariable long campanhaId) {
        return handouts.listar(campanhaId, eu.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public HandoutDto criar(UsuarioLogado eu, @PathVariable long campanhaId,
                            @Valid @RequestBody PedidoDeHandout pedido) {
        return handouts.criar(campanhaId, eu.id(), pedido);
    }

    @PutMapping("/{handoutId}")
    public HandoutDto editar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long handoutId,
                             @Valid @RequestBody PedidoDeHandout pedido) {
        return handouts.editar(campanhaId, handoutId, eu.id(), pedido);
    }

    @PostMapping("/{handoutId}/revelar")
    public HandoutDto revelar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long handoutId) {
        return handouts.revelar(campanhaId, handoutId, eu.id());
    }

    @PostMapping("/{handoutId}/esconder")
    public HandoutDto esconder(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long handoutId) {
        return handouts.esconder(campanhaId, handoutId, eu.id());
    }

    @DeleteMapping("/{handoutId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long handoutId) {
        handouts.apagar(campanhaId, handoutId, eu.id());
    }

    /** 200 com a imagem crua, ou 204 se o handout não tem imagem. */
    @GetMapping("/{handoutId}/imagem")
    public ResponseEntity<byte[]> imagem(UsuarioLogado eu, @PathVariable long campanhaId,
                                         @PathVariable long handoutId) {
        return handouts.imagem(campanhaId, handoutId, eu.id())
                .map(i -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(i.getTipo()))
                        .cacheControl(CacheControl.noCache().cachePrivate())
                        .body(i.getImagem()))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PutMapping("/{handoutId}/imagem")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void trocarImagem(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long handoutId,
                             @RequestBody byte[] arquivo) {
        handouts.trocarImagem(campanhaId, handoutId, eu.id(), arquivo);
    }

    @DeleteMapping("/{handoutId}/imagem")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void tirarImagem(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long handoutId) {
        handouts.tirarImagem(campanhaId, handoutId, eu.id());
    }
}
