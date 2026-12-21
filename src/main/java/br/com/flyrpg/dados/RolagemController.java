package br.com.flyrpg.dados;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.dados.dto.PedidoDeRolagem;
import br.com.flyrpg.dados.dto.RolagemDto;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** O rolador de dados, com histórico de quem está logado. */
@RestController
@RequestMapping("/api/rolagens")
public class RolagemController {

    private final RolagemService rolagens;

    public RolagemController(RolagemService rolagens) {
        this.rolagens = rolagens;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RolagemDto rolar(UsuarioLogado eu, @Valid @RequestBody PedidoDeRolagem pedido) {
        return rolagens.rolar(eu.id(), pedido);
    }

    /** As últimas rolagens, da mais nova pra mais velha (padrão 20, no máximo 100). */
    @GetMapping
    public List<RolagemDto> historico(UsuarioLogado eu, @RequestParam(defaultValue = "20") int quantas) {
        return rolagens.historico(eu.id(), quantas);
    }
}
