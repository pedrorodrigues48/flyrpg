package br.com.flyrpg.mapa;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.mapa.dto.MapaDto;
import br.com.flyrpg.mapa.dto.PedidoDeFicha;
import br.com.flyrpg.mapa.dto.PedidoDeMovimento;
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

/** O mapa simples de uma campanha. */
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
