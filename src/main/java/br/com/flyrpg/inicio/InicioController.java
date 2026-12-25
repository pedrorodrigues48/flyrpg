package br.com.flyrpg.inicio;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** A primeira tela do portal. Só leitura. */
@RestController
@RequestMapping("/api/inicio")
public class InicioController {

    private final InicioService inicio;

    public InicioController(InicioService inicio) {
        this.inicio = inicio;
    }

    @GetMapping
    public InicioDto ver(UsuarioLogado eu) {
        return inicio.ver(eu.id());
    }
}
