package br.com.flyrpg.conteudo;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.conteudo.dto.ConteudoDaCampanhaDto;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** O que a mesa criou para a campanha: só o mestre vê os pedidos e decide. */
@RestController
@RequestMapping("/api/campanhas/{campanhaId}/conteudos")
public class ConteudoDaCampanhaController {

    private final LiberacaoService liberacoes;

    public ConteudoDaCampanhaController(LiberacaoService liberacoes) {
        this.liberacoes = liberacoes;
    }

    /** Os pedidos primeiro, depois o que já foi aprovado. */
    @GetMapping
    public List<ConteudoDaCampanhaDto> listar(UsuarioLogado eu, @PathVariable long campanhaId) {
        return liberacoes.daCampanha(campanhaId, eu.id());
    }

    @PutMapping("/{conteudoId}")
    public List<ConteudoDaCampanhaDto> aprovar(UsuarioLogado eu, @PathVariable long campanhaId,
                                               @PathVariable long conteudoId) {
        return liberacoes.aprovar(campanhaId, conteudoId, eu.id());
    }

    /** Recusar um pedido ou tirar da campanha. */
    @DeleteMapping("/{conteudoId}")
    public List<ConteudoDaCampanhaDto> tirar(UsuarioLogado eu, @PathVariable long campanhaId,
                                             @PathVariable long conteudoId) {
        return liberacoes.tirar(campanhaId, conteudoId, eu.id());
    }
}
