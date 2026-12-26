package br.com.flyrpg.combate;

import br.com.flyrpg.bestiario.dto.MonstroDto;
import br.com.flyrpg.combate.dto.CombateDto;
import br.com.flyrpg.combate.dto.DanoAplicadoDto;
import br.com.flyrpg.combate.dto.DesfeitoDto;
import br.com.flyrpg.combate.dto.HabilidadeRoladaDto;
import br.com.flyrpg.combate.dto.LinhaDoRegistroDto;
import br.com.flyrpg.combate.dto.PedidoDeCombate;
import br.com.flyrpg.combate.dto.PedidoDeCombatente;
import br.com.flyrpg.combate.dto.PedidoDeCondicao;
import br.com.flyrpg.combate.dto.PedidoDeDano;
import br.com.flyrpg.combate.dto.PedidoDeHabilidade;
import br.com.flyrpg.combate.dto.PedidoDeIniciativa;
import br.com.flyrpg.combate.dto.PedidoDeMonstroNoCombate;
import br.com.flyrpg.comum.seguranca.UsuarioLogado;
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

/** O rastreador de iniciativa. A mesa toda lê; só o mestre conduz. */
@RestController
@RequestMapping("/api/campanhas/{campanhaId}/combate")
public class CombateController {

    private final CombateService combate;
    private final GolpeService golpes;

    public CombateController(CombateService combate, GolpeService golpes) {
        this.combate = combate;
        this.golpes = golpes;
    }

    @GetMapping
    public CombateDto ver(UsuarioLogado eu, @PathVariable long campanhaId) {
        return combate.ver(campanhaId, eu.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CombateDto comecar(UsuarioLogado eu, @PathVariable long campanhaId, @RequestBody PedidoDeCombate pedido) {
        return combate.comecar(campanhaId, eu.id(), pedido);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void encerrar(UsuarioLogado eu, @PathVariable long campanhaId) {
        combate.encerrar(campanhaId, eu.id());
    }

    @PostMapping("/monstros")
    public CombateDto adicionarMonstros(UsuarioLogado eu, @PathVariable long campanhaId,
                                        @Valid @RequestBody PedidoDeMonstroNoCombate pedido) {
        return combate.adicionarMonstros(campanhaId, eu.id(), pedido);
    }

    @PostMapping("/rolar-iniciativa")
    public CombateDto rolarIniciativa(UsuarioLogado eu, @PathVariable long campanhaId) {
        return combate.rolarIniciativa(campanhaId, eu.id());
    }

    /** O jogador rola a do próprio personagem. */
    @PostMapping("/minha-iniciativa")
    public CombateDto rolarMinhaIniciativa(UsuarioLogado eu, @PathVariable long campanhaId,
                                           @Valid @RequestBody PedidoDeIniciativa pedido) {
        return combate.rolarMinhaIniciativa(campanhaId, eu.id(), pedido);
    }

    /** O que aconteceu, do mais novo para o mais antigo. Continua aqui depois que o combate acaba, até o próximo. */
    @GetMapping("/registro")
    public List<LinhaDoRegistroDto> registro(UsuarioLogado eu, @PathVariable long campanhaId) {
        return combate.registro(campanhaId, eu.id());
    }

    @PostMapping("/desfazer")
    public DesfeitoDto desfazer(UsuarioLogado eu, @PathVariable long campanhaId) {
        return combate.desfazer(campanhaId, eu.id());
    }

    @PutMapping("/combatentes/{combatenteId}/condicoes/{condicao}")
    public CombateDto darCondicao(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long combatenteId,
                                  @PathVariable String condicao, @Valid @RequestBody PedidoDeCondicao pedido) {
        return combate.darCondicao(campanhaId, combatenteId, condicao, eu.id(), pedido.rodadas());
    }

    @DeleteMapping("/combatentes/{combatenteId}/condicoes/{condicao}")
    public CombateDto tirarCondicao(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long combatenteId,
                                    @PathVariable String condicao) {
        return combate.tirarCondicao(campanhaId, combatenteId, condicao, eu.id());
    }

    @PostMapping("/proximo-turno")
    public CombateDto proximoTurno(UsuarioLogado eu, @PathVariable long campanhaId) {
        return combate.proximoTurno(campanhaId, eu.id());
    }

    @PutMapping("/combatentes/{combatenteId}")
    public CombateDto mudar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long combatenteId,
                            @Valid @RequestBody PedidoDeCombatente pedido) {
        return combate.mudar(campanhaId, combatenteId, eu.id(), pedido);
    }

    /** Só o mestre: a ficha do monstro, com as ações e as defesas. */
    @GetMapping("/combatentes/{combatenteId}/monstro")
    public MonstroDto monstro(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long combatenteId) {
        return golpes.monstro(campanhaId, combatenteId, eu.id());
    }

    /** Rola uma ação do monstro: o ataque, se tem, e os danos. Não aplica em ninguém. */
    @PostMapping("/combatentes/{combatenteId}/habilidades/{posicao}/rolar")
    public HabilidadeRoladaDto rolar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long combatenteId,
                                     @PathVariable int posicao, @RequestBody PedidoDeHabilidade pedido) {
        return golpes.rolar(campanhaId, combatenteId, posicao, eu.id(), pedido);
    }

    /** Aplica o dano nos alvos, com a resistência, a imunidade e a vulnerabilidade de cada um. */
    @PostMapping("/dano")
    public DanoAplicadoDto aplicarDano(UsuarioLogado eu, @PathVariable long campanhaId,
                                       @Valid @RequestBody PedidoDeDano pedido) {
        return golpes.aplicar(campanhaId, eu.id(), pedido);
    }

    @DeleteMapping("/combatentes/{combatenteId}")
    public CombateDto tirar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long combatenteId) {
        return combate.tirar(campanhaId, combatenteId, eu.id());
    }
}
