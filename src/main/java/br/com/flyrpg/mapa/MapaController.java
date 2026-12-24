package br.com.flyrpg.mapa;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.mapa.dto.MapaDto;
import br.com.flyrpg.mapa.dto.PedidoDeFicha;
import br.com.flyrpg.mapa.dto.PedidoDeGrade;
import br.com.flyrpg.mapa.dto.PedidoDeMovimento;
import br.com.flyrpg.mapa.dto.PedidoDeNevoa;
import jakarta.validation.Valid;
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

/** O mapa de uma campanha. */
@RestController
@RequestMapping("/api/campanhas/{campanhaId}/mapa")
public class MapaController {

    private final MapaService mapa;

    public MapaController(MapaService mapa) {
        this.mapa = mapa;
    }

    @GetMapping
    public MapaDto ver(UsuarioLogado eu, @PathVariable long campanhaId) {
        return mapa.ver(campanhaId, eu.id());
    }

    /** 200 com a imagem, ou 204 se não tem. Com névoa, a do jogador já vem com o resto coberto. */
    @GetMapping("/imagem")
    public ResponseEntity<byte[]> imagem(UsuarioLogado eu, @PathVariable long campanhaId) {
        return mapa.imagem(campanhaId, eu.id())
                .map(i -> ResponseEntity.ok().contentType(MediaType.parseMediaType(i.tipo()))
                        .cacheControl(CacheControl.noStore()).body(i.bytes()))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PutMapping("/imagem")
    public MapaDto trocarImagem(UsuarioLogado eu, @PathVariable long campanhaId, @RequestBody byte[] arquivo) {
        return mapa.trocarImagem(campanhaId, eu.id(), arquivo);
    }

    @DeleteMapping("/imagem")
    public MapaDto tirarImagem(UsuarioLogado eu, @PathVariable long campanhaId) {
        return mapa.tirarImagem(campanhaId, eu.id());
    }

    @PutMapping("/grade")
    public MapaDto mudarGrade(UsuarioLogado eu, @PathVariable long campanhaId, @Valid @RequestBody PedidoDeGrade pedido) {
        return mapa.mudarGrade(campanhaId, eu.id(), pedido);
    }

    @PutMapping("/nevoa")
    public MapaDto mudarNevoa(UsuarioLogado eu, @PathVariable long campanhaId, @RequestBody PedidoDeNevoa pedido) {
        return mapa.mudarNevoa(campanhaId, eu.id(), pedido);
    }

    /** Mostra um ponto para quem está na mesa agora. */
    @PostMapping("/ponto")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void marcarPonto(UsuarioLogado eu, @PathVariable long campanhaId, @Valid @RequestBody PedidoDeMovimento onde) {
        mapa.marcarPonto(campanhaId, eu.id(), onde);
    }

    @PostMapping("/fichas")
    @ResponseStatus(HttpStatus.CREATED)
    public MapaDto colocar(UsuarioLogado eu, @PathVariable long campanhaId, @Valid @RequestBody PedidoDeFicha pedido) {
        return mapa.colocar(campanhaId, eu.id(), pedido);
    }

    @PutMapping("/fichas/{fichaId}")
    public MapaDto mover(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long fichaId,
                         @Valid @RequestBody PedidoDeMovimento pedido) {
        return mapa.mover(campanhaId, fichaId, eu.id(), pedido);
    }

    @DeleteMapping("/fichas/{fichaId}")
    public MapaDto tirar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long fichaId) {
        return mapa.tirar(campanhaId, fichaId, eu.id());
    }
}
