package br.com.flyrpg.calendario;

import br.com.flyrpg.calendario.dto.CalendarioDto;
import br.com.flyrpg.calendario.dto.PedidoDeAvanco;
import br.com.flyrpg.calendario.dto.PedidoDeCalendario;
import br.com.flyrpg.calendario.dto.PedidoDeNota;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/campanhas/{campanhaId}/calendario")
public class CalendarioController {

    private final CalendarioService calendario;

    public CalendarioController(CalendarioService calendario) {
        this.calendario = calendario;
    }

    @GetMapping
    public CalendarioDto ver(UsuarioLogado eu, @PathVariable long campanhaId,
                             @RequestParam(required = false) Integer ano, @RequestParam(required = false) Integer mes) {
        return calendario.ver(campanhaId, eu.id(), ano, mes);
    }

    @PutMapping
    public CalendarioDto montar(UsuarioLogado eu, @PathVariable long campanhaId, @Valid @RequestBody PedidoDeCalendario pedido) {
        return calendario.montar(campanhaId, eu.id(), pedido);
    }

    @PostMapping("/avanco")
    public CalendarioDto avancar(UsuarioLogado eu, @PathVariable long campanhaId, @Valid @RequestBody PedidoDeAvanco pedido) {
        return calendario.avancar(campanhaId, eu.id(), pedido.dias());
    }

    @PostMapping("/notas")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void anotar(UsuarioLogado eu, @PathVariable long campanhaId, @Valid @RequestBody PedidoDeNota pedido) {
        calendario.anotar(campanhaId, eu.id(), pedido);
    }

    @PutMapping("/notas/{notaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void mudarNota(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long notaId,
                          @Valid @RequestBody PedidoDeNota pedido) {
        calendario.mudarNota(campanhaId, notaId, eu.id(), pedido);
    }

    @DeleteMapping("/notas/{notaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagarNota(UsuarioLogado eu, @PathVariable long campanhaId, @PathVariable long notaId) {
        calendario.apagarNota(campanhaId, notaId, eu.id());
    }
}
