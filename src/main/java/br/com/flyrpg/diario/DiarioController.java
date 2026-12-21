package br.com.flyrpg.diario;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.diario.dto.AnotacaoDto;
import br.com.flyrpg.diario.dto.PedidoDeAnotacao;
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

/** Diário do personagem: anotações livres, da mais nova pra mais velha. */
@RestController
@RequestMapping("/api/personagens/{id}/diario")
public class DiarioController {

    private final DiarioService diario;

    public DiarioController(DiarioService diario) {
        this.diario = diario;
    }

    @GetMapping
    public List<AnotacaoDto> listar(UsuarioLogado eu, @PathVariable long id) {
        return diario.listar(id, eu.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AnotacaoDto escrever(UsuarioLogado eu, @PathVariable long id, @Valid @RequestBody PedidoDeAnotacao pedido) {
        return diario.escrever(id, eu.id(), pedido);
    }

    @GetMapping("/{anotacaoId}")
    public AnotacaoDto ler(UsuarioLogado eu, @PathVariable long id, @PathVariable long anotacaoId) {
        return diario.ler(id, eu.id(), anotacaoId);
    }

    @PutMapping("/{anotacaoId}")
    public AnotacaoDto reescrever(UsuarioLogado eu, @PathVariable long id, @PathVariable long anotacaoId,
                                  @Valid @RequestBody PedidoDeAnotacao pedido) {
        return diario.reescrever(id, eu.id(), anotacaoId, pedido);
    }

    @DeleteMapping("/{anotacaoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(UsuarioLogado eu, @PathVariable long id, @PathVariable long anotacaoId) {
        diario.apagar(id, eu.id(), anotacaoId);
    }
}
