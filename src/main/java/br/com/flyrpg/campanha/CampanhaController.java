package br.com.flyrpg.campanha;

import br.com.flyrpg.campanha.dto.CampanhaDto;
import br.com.flyrpg.campanha.dto.EscudoDto;
import br.com.flyrpg.campanha.dto.PedidoDeCampanha;
import br.com.flyrpg.campanha.dto.PedidoDePersonagemNaMesa;
import br.com.flyrpg.campanha.dto.ResumoDeCampanhaDto;
import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.personagem.dto.FichaDto;
import br.com.flyrpg.retrato.RetratoController;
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

/** As campanhas de quem está logado, como mestre ou como jogador. */
@RestController
@RequestMapping("/api/campanhas")
public class CampanhaController {

    private final CampanhaService campanhas;
    private final EscudoService escudo;

    public CampanhaController(CampanhaService campanhas, EscudoService escudo) {
        this.campanhas = campanhas;
        this.escudo = escudo;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CampanhaDto criar(UsuarioLogado eu, @Valid @RequestBody PedidoDeCampanha pedido) {
        return campanhas.criar(eu.id(), pedido);
    }

    @GetMapping
    public List<ResumoDeCampanhaDto> minhas(UsuarioLogado eu) {
        return campanhas.minhas(eu.id());
    }

    @GetMapping("/{id}")
    public CampanhaDto ver(UsuarioLogado eu, @PathVariable long id) {
        return campanhas.ver(id, eu.id());
    }

    /** O retrato do personagem de alguém da mesa: 204 se não tem. */
    @GetMapping("/{id}/membros/{membroId}/retrato")
    public ResponseEntity<byte[]> retrato(UsuarioLogado eu, @PathVariable long id, @PathVariable long membroId) {
        return RetratoController.resposta(campanhas.retratoNaMesa(id, eu.id(), membroId));
    }

    /** O Escudo do Mestre: só o mestre. */
    @GetMapping("/{id}/escudo")
    public EscudoDto escudo(UsuarioLogado eu, @PathVariable long id) {
        return escudo.ver(id, eu.id());
    }

    /** A ficha de um jogador, só para o mestre olhar. */
    @GetMapping("/{id}/membros/{membroId}/ficha")
    public FichaDto fichaDoMembro(UsuarioLogado eu, @PathVariable long id, @PathVariable long membroId) {
        return escudo.fichaDe(id, eu.id(), membroId);
    }

    @PutMapping("/{id}")
    public CampanhaDto editar(UsuarioLogado eu, @PathVariable long id, @Valid @RequestBody PedidoDeCampanha pedido) {
        return campanhas.editar(id, eu.id(), pedido);
    }

    /** Gera outro código: o convite antigo para de funcionar. */
    @PostMapping("/{id}/convite")
    public CampanhaDto trocarCodigoDeConvite(UsuarioLogado eu, @PathVariable long id) {
        return campanhas.trocarCodigoDeConvite(id, eu.id());
    }

    @PutMapping("/{id}/personagem")
    public CampanhaDto escolherPersonagem(UsuarioLogado eu, @PathVariable long id,
                                          @RequestBody PedidoDePersonagemNaMesa pedido) {
        return campanhas.escolherPersonagem(id, eu.id(), pedido.personagemId());
    }

    @DeleteMapping("/{id}/membros/{membroId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(UsuarioLogado eu, @PathVariable long id, @PathVariable long membroId) {
        campanhas.remover(id, eu.id(), membroId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(UsuarioLogado eu, @PathVariable long id) {
        campanhas.apagar(id, eu.id());
    }
}
