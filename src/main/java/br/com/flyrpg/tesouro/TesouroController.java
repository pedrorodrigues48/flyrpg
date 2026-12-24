package br.com.flyrpg.tesouro;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.tesouro.dto.EntregaDto;
import br.com.flyrpg.tesouro.dto.PedidoDeRecompensa;
import br.com.flyrpg.tesouro.dto.PedidoDeTesouro;
import br.com.flyrpg.tesouro.dto.RecompensaDto;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Tesouros e recompensas da campanha. */
@RestController
@RequestMapping("/api/campanhas/{campanhaId}/tesouros")
public class TesouroController {

    private final TesouroService tesouros;

    public TesouroController(TesouroService tesouros) {
        this.tesouros = tesouros;
    }

    @GetMapping
    public List<EntregaDto> listar(UsuarioLogado eu, @PathVariable long campanhaId) {
        return tesouros.listar(campanhaId, eu.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public List<EntregaDto> entregar(UsuarioLogado eu, @PathVariable long campanhaId,
                                     @Valid @RequestBody PedidoDeTesouro pedido) {
        return tesouros.entregar(campanhaId, eu.id(), pedido);
    }

    /** XP e inspiração para quem o mestre escolher. */
    @PostMapping("/recompensas")
    @ResponseStatus(HttpStatus.CREATED)
    public RecompensaDto recompensar(UsuarioLogado eu, @PathVariable long campanhaId,
                                     @Valid @RequestBody PedidoDeRecompensa pedido) {
        return tesouros.recompensar(campanhaId, eu.id(), pedido);
    }
}
