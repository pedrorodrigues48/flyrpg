package br.com.flyrpg.op;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.conteudo.dto.ConteudoDto;
import br.com.flyrpg.op.dto.AgenteDto;
import br.com.flyrpg.op.dto.MesaDoOp.AcaoRolada;
import br.com.flyrpg.op.dto.MesaDoOp.DanoAplicado;
import br.com.flyrpg.op.dto.MesaDoOp.LinhaDoEscudo;
import br.com.flyrpg.op.dto.MesaDoOp.PedidoDeAcao;
import br.com.flyrpg.op.dto.MesaDoOp.PedidoDeDanoNoOp;
import br.com.flyrpg.op.dto.MesaDoOp.PedidoDeRecompensaDoOp;
import br.com.flyrpg.op.dto.MesaDoOp.PresencaRolada;
import br.com.flyrpg.regras.op.Ameaca;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** O que a campanha do OP tem de próprio, tudo só do mestre. O resto é o de toda campanha, em /api/campanhas. */
@RestController
@RequestMapping("/api/op/campanhas/{campanhaId}")
public class CampanhaDoOpController {

    private final MesaDoOpService mesa;
    private final GolpeDoOpService golpes;
    private final Ameacas ameacas;

    public CampanhaDoOpController(MesaDoOpService mesa, GolpeDoOpService golpes, Ameacas ameacas) {
        this.mesa = mesa;
        this.golpes = golpes;
        this.ameacas = ameacas;
    }

    @GetMapping("/escudo")
    public List<LinhaDoEscudo> escudo(UsuarioLogado eu, @PathVariable long campanhaId) {
        return mesa.escudo(campanhaId, eu.id());
    }

    /** A ficha de um jogador, só para o mestre olhar. */
    @GetMapping("/membros/{membroId}/agente")
    public AgenteDto agente(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long membroId) {
        return mesa.agenteDe(campanhaId, eu.id(), membroId);
    }

    /** Dá NEX para escolher na ficha, e prestígio. */
    @PostMapping("/recompensas")
    public List<LinhaDoEscudo> recompensar(UsuarioLogado eu, @PathVariable long campanhaId,
                                           @Valid @RequestBody PedidoDeRecompensaDoOp pedido) {
        return mesa.recompensar(campanhaId, eu.id(), pedido);
    }

    /** As que o mestre pode pôr num encontro ou no combate. */
    @GetMapping("/ameacas")
    public List<ConteudoDto> ameacas(UsuarioLogado eu, @PathVariable long campanhaId) {
        return ameacas.listar(campanhaId, eu.id());
    }

    @GetMapping("/combate/combatentes/{combatenteId}/ameaca")
    public Ameaca ameaca(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long combatenteId) {
        return golpes.ameaca(campanhaId, combatenteId, eu.id());
    }

    /** Rola uma ação da ameaça. Não aplica em ninguém. */
    @PostMapping("/combate/combatentes/{combatenteId}/acoes/{posicao}/rolar")
    public AcaoRolada rolar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long combatenteId,
                            @PathVariable int posicao, @Valid @RequestBody PedidoDeAcao pedido) {
        return golpes.rolar(campanhaId, combatenteId, posicao, eu.id(), pedido);
    }

    /** Rola o susto de ver a ameaça e a Vontade de cada agente. Não aplica em ninguém. */
    @PostMapping("/combate/combatentes/{combatenteId}/presenca")
    public PresencaRolada presenca(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long combatenteId,
                                   @Valid @RequestBody PedidoDeAcao pedido) {
        return golpes.presenca(campanhaId, combatenteId, eu.id(), pedido);
    }

    /** Aplica o dano nos alvos, com o que cada um aguenta. O mental tira a Sanidade dos agentes. */
    @PostMapping("/combate/dano")
    public DanoAplicado aplicarDano(UsuarioLogado eu, @PathVariable long campanhaId, @Valid @RequestBody PedidoDeDanoNoOp pedido) {
        return golpes.aplicar(campanhaId, eu.id(), pedido);
    }
}
