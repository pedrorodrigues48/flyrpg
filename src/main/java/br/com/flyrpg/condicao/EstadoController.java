package br.com.flyrpg.condicao;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.condicao.dto.DanoDto;
import br.com.flyrpg.condicao.dto.DescansoCurtoDto;
import br.com.flyrpg.condicao.dto.EstadoDto;
import br.com.flyrpg.condicao.dto.PedidoDeCondicao;
import br.com.flyrpg.condicao.dto.PedidoDeCura;
import br.com.flyrpg.condicao.dto.PedidoDeDano;
import br.com.flyrpg.condicao.dto.PedidoDeDescansoCurto;
import br.com.flyrpg.condicao.dto.PedidoDeExaustao;
import br.com.flyrpg.condicao.dto.PedidoDeInspiracao;
import br.com.flyrpg.condicao.dto.TesteContraMorteDto;
import br.com.flyrpg.regras.dnd5e.Condicao;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** PV, condições, testes contra a morte e descansos do personagem. */
@RestController
@RequestMapping("/api/personagens/{id}")
public class EstadoController {

    private final EstadoService estados;

    public EstadoController(EstadoService estados) {
        this.estados = estados;
    }

    @GetMapping("/estado")
    public EstadoDto ver(UsuarioLogado eu, @PathVariable long id) {
        return estados.ver(id, eu.id());
    }

    /** Se estiver mantendo uma magia, o servidor rola a salvaguarda de concentração. */
    @PostMapping("/estado/dano")
    public DanoDto sofrerDano(UsuarioLogado eu, @PathVariable long id, @Valid @RequestBody PedidoDeDano pedido) {
        return estados.sofrerDano(id, eu.id(), pedido.valor(), pedido.critico());
    }

    @PostMapping("/estado/cura")
    public EstadoDto curar(UsuarioLogado eu, @PathVariable long id, @Valid @RequestBody PedidoDeCura pedido) {
        return estados.curar(id, eu.id(), pedido.valor());
    }

    /** PV temporários não se somam: fica o maior. */
    @PostMapping("/estado/pv-temporarios")
    public EstadoDto ganharTemporarios(UsuarioLogado eu, @PathVariable long id,
                                       @Valid @RequestBody PedidoDeCura pedido) {
        return estados.ganharTemporarios(id, eu.id(), pedido.valor());
    }

    /** Os temporários acabaram ou o jogador corrigiu o número: tira só deles. */
    @PostMapping("/estado/pv-temporarios/perder")
    public EstadoDto perderTemporarios(UsuarioLogado eu, @PathVariable long id,
                                       @Valid @RequestBody PedidoDeCura pedido) {
        return estados.perderTemporarios(id, eu.id(), pedido.valor());
    }

    @PostMapping("/estado/testes-contra-morte")
    public TesteContraMorteDto testeContraMorte(UsuarioLogado eu, @PathVariable long id) {
        return estados.testeContraMorte(id, eu.id());
    }

    @PostMapping("/estado/estabilizar")
    public EstadoDto estabilizar(UsuarioLogado eu, @PathVariable long id) {
        return estados.estabilizar(id, eu.id());
    }

    @PostMapping("/estado/condicoes")
    public EstadoDto aplicarCondicao(UsuarioLogado eu, @PathVariable long id,
                                     @Valid @RequestBody PedidoDeCondicao pedido) {
        return estados.aplicarCondicao(id, eu.id(), pedido.condicao());
    }

    @DeleteMapping("/estado/condicoes/{condicao}")
    public EstadoDto removerCondicao(UsuarioLogado eu, @PathVariable long id, @PathVariable Condicao condicao) {
        return estados.removerCondicao(id, eu.id(), condicao);
    }

    @PutMapping("/estado/exaustao")
    public EstadoDto mudarExaustao(UsuarioLogado eu, @PathVariable long id, @RequestBody PedidoDeExaustao pedido) {
        return estados.mudarExaustao(id, eu.id(), pedido.nivel());
    }

    @PutMapping("/estado/inspiracao")
    public EstadoDto mudarInspiracao(UsuarioLogado eu, @PathVariable long id, @RequestBody PedidoDeInspiracao pedido) {
        return estados.mudarInspiracao(id, eu.id(), pedido.tem());
    }

    /** Gasta dados de vida pra recuperar PV. O Bruxo recupera os espaços de pacto. */
    @PostMapping("/descansos/curto")
    public DescansoCurtoDto descansoCurto(UsuarioLogado eu, @PathVariable long id,
                                          @Valid @RequestBody PedidoDeDescansoCurto pedido) {
        return estados.descansoCurto(id, eu.id(), pedido);
    }

    /** PV cheio, metade dos dados de vida, todos os espaços e um nível de exaustão a menos. */
    @PostMapping("/descansos/longo")
    public EstadoDto descansoLongo(UsuarioLogado eu, @PathVariable long id) {
        return estados.descansoLongo(id, eu.id());
    }
}
