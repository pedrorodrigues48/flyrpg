package br.com.flyrpg.inicio;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.regras.Sistema;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** A primeira tela do portal. Só leitura. */
@RestController
@RequestMapping("/api/inicio")
public class InicioController {

    private final InicioService inicio;
    private final SistemasService sistemas;

    public InicioController(InicioService inicio, SistemasService sistemas) {
        this.inicio = inicio;
        this.sistemas = sistemas;
    }

    @GetMapping
    public InicioDto ver(UsuarioLogado eu, @RequestParam(defaultValue = "DND_5E") Sistema sistema) {
        return inicio.ver(eu.id(), sistema);
    }

    /** A escolha do sistema: o nome de cada um e o que a pessoa já tem nele. */
    @GetMapping("/sistemas")
    public List<SistemaDto> sistemas(UsuarioLogado eu) {
        return sistemas.ver(eu.id());
    }
}
