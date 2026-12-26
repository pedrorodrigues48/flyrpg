package br.com.flyrpg.op;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.op.dto.CatalogoDoOpDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CatalogoDoOpController {

    private final CatalogoDoOpService catalogo;

    public CatalogoDoOpController(CatalogoDoOpService catalogo) {
        this.catalogo = catalogo;
    }

    @GetMapping("/api/op/catalogo")
    public CatalogoDoOpDto ver(UsuarioLogado eu) {
        return catalogo.para(eu.id());
    }
}
