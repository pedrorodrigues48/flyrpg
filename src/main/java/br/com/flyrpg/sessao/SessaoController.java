package br.com.flyrpg.sessao;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.sessao.dto.PedidoDeSessao;
import br.com.flyrpg.sessao.dto.RascunhoDto;
import br.com.flyrpg.sessao.dto.SessaoDto;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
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

/** As sessões de uma campanha. */
@RestController
@RequestMapping("/api/campanhas/{campanhaId}/sessoes")
public class SessaoController {

    private final SessaoService sessoes;

    public SessaoController(SessaoService sessoes) {
        this.sessoes = sessoes;
    }

    @GetMapping
    public List<SessaoDto> listar(UsuarioLogado eu, @PathVariable long campanhaId) {
        return sessoes.listar(campanhaId, eu.id());
    }

    /** "Na última sessão...": 204 quando nenhuma tem resumo ainda. */
    @GetMapping("/ultima")
    public ResponseEntity<SessaoDto> ultima(UsuarioLogado eu, @PathVariable long campanhaId) {
        return sessoes.ultima(campanhaId, eu.id()).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.noContent().build());
    }

    @GetMapping("/{sessaoId}/rascunho")
    public RascunhoDto rascunho(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long sessaoId) {
        return sessoes.rascunho(campanhaId, sessaoId, eu.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SessaoDto criar(UsuarioLogado eu, @PathVariable long campanhaId, @Valid @RequestBody PedidoDeSessao pedido) {
        return sessoes.criar(campanhaId, eu.id(), pedido);
    }

    @PutMapping("/{sessaoId}")
    public SessaoDto editar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long sessaoId,
                            @Valid @RequestBody PedidoDeSessao pedido) {
        return sessoes.editar(campanhaId, sessaoId, eu.id(), pedido);
    }

    @DeleteMapping("/{sessaoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long sessaoId) {
        sessoes.apagar(campanhaId, sessaoId, eu.id());
    }
}
