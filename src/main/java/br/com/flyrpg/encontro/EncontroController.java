package br.com.flyrpg.encontro;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.encontro.dto.EncontroDto;
import br.com.flyrpg.encontro.dto.PedidoDeEncontro;
import br.com.flyrpg.encontro.dto.PedidoDeEncontro.PedidoDeCriatura;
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

/** Os encontros de uma campanha: só do mestre. */
@RestController
@RequestMapping("/api/campanhas/{campanhaId}/encontros")
public class EncontroController {

    private final EncontroService encontros;

    public EncontroController(EncontroService encontros) {
        this.encontros = encontros;
    }

    @GetMapping
    public List<EncontroDto> listar(UsuarioLogado eu, @PathVariable long campanhaId) {
        return encontros.listar(campanhaId, eu.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EncontroDto criar(UsuarioLogado eu, @PathVariable long campanhaId, @Valid @RequestBody PedidoDeEncontro pedido) {
        return encontros.criar(campanhaId, eu.id(), pedido);
    }

    /** Mede um encontro sem salvar. */
    @PostMapping("/avaliar")
    public EncontroDto avaliar(UsuarioLogado eu, @PathVariable long campanhaId,
                               @Valid @RequestBody List<@Valid PedidoDeCriatura> criaturas) {
        return encontros.avaliar(campanhaId, eu.id(), criaturas);
    }

    @PutMapping("/{encontroId}")
    public EncontroDto editar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long encontroId,
                              @Valid @RequestBody PedidoDeEncontro pedido) {
        return encontros.editar(campanhaId, encontroId, eu.id(), pedido);
    }

    @DeleteMapping("/{encontroId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long encontroId) {
        encontros.apagar(campanhaId, encontroId, eu.id());
    }
}
