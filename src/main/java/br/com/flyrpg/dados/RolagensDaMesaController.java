package br.com.flyrpg.dados;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.dados.dto.RolagemNaMesaDto;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** O histórico de rolagens compartilhado de uma campanha. Para rolar, é o mesmo POST /api/rolagens. */
@RestController
public class RolagensDaMesaController {

    private final RolagemService rolagens;

    public RolagensDaMesaController(RolagemService rolagens) {
        this.rolagens = rolagens;
    }

    @GetMapping("/api/campanhas/{id}/rolagens")
    public List<RolagemNaMesaDto> daMesa(UsuarioLogado eu, @PathVariable long id,
                                         @RequestParam(defaultValue = "30") int quantas) {
        return rolagens.daMesa(id, eu.id(), quantas);
    }
}
