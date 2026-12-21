package br.com.flyrpg.combate;

import br.com.flyrpg.combate.dto.CombateDto;
import br.com.flyrpg.combate.dto.PedidoDeCombate;
import br.com.flyrpg.combate.dto.PedidoDeCombatente;
import br.com.flyrpg.combate.dto.PedidoDeMonstroNoCombate;
import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import jakarta.validation.Valid;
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

    public CombateController(CombateService combate) {
        this.combate = combate;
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

    @PostMapping("/proximo-turno")
    public CombateDto proximoTurno(UsuarioLogado eu, @PathVariable long campanhaId) {
        return combate.proximoTurno(campanhaId, eu.id());
    }

    @PutMapping("/combatentes/{combatenteId}")
    public CombateDto mudar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long combatenteId,
                            @Valid @RequestBody PedidoDeCombatente pedido) {
        return combate.mudar(campanhaId, combatenteId, eu.id(), pedido);
    }

    @DeleteMapping("/combatentes/{combatenteId}")
    public CombateDto tirar(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long combatenteId) {
        return combate.tirar(campanhaId, combatenteId, eu.id());
    }
}
