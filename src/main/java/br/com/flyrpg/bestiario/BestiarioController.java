package br.com.flyrpg.bestiario;

import br.com.flyrpg.bestiario.dto.MonstroDto;
import br.com.flyrpg.bestiario.dto.PedidoDeMonstro;
import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.regras.dnd5e.srd.Monstros;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** O bestiário: monstros do SRD (públicos) e os da campanha (só do mestre). */
@RestController
public class BestiarioController {

    private final BestiarioService bestiario;

    public BestiarioController(BestiarioService bestiario) {
        this.bestiario = bestiario;
    }

    @GetMapping("/api/compendio/monstros")
    public List<MonstroDto> doSrd() {
        return Monstros.todos().stream().map(MonstroDto::doSrd).toList();
    }

    @GetMapping("/api/campanhas/{campanhaId}/monstros")
    public List<MonstroDto> daCampanha(UsuarioLogado eu, @PathVariable long campanhaId) {
        return bestiario.listar(campanhaId, eu.id());
    }

    @PostMapping("/api/campanhas/{campanhaId}/monstros")
    @ResponseStatus(HttpStatus.CREATED)
    public MonstroDto criar(UsuarioLogado eu, @PathVariable long campanhaId, @Valid @RequestBody PedidoDeMonstro pedido) {
        return bestiario.criar(campanhaId, eu.id(), pedido);
    }

    @PutMapping("/api/campanhas/{campanhaId}/monstros/{monstroId}")
    public MonstroDto editar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long monstroId,
                             @Valid @RequestBody PedidoDeMonstro pedido) {
        return bestiario.editar(campanhaId, monstroId, eu.id(), pedido);
    }

    @DeleteMapping("/api/campanhas/{campanhaId}/monstros/{monstroId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long monstroId) {
        bestiario.apagar(campanhaId, monstroId, eu.id());
    }
}
