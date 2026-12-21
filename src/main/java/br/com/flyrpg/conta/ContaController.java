package br.com.flyrpg.conta;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.conta.dto.ContaDto;
import br.com.flyrpg.conta.dto.PedidoDeCadastro;
import br.com.flyrpg.conta.dto.PedidoDeLogin;
import br.com.flyrpg.conta.dto.TokenDeAcesso;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Cadastro, login e "quem sou eu". Só recebe, valida e repassa pro service. */
@RestController
@RequestMapping("/api/contas")
public class ContaController {

    private final ContaService contas;

    public ContaController(ContaService contas) {
        this.contas = contas;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContaDto cadastrar(@Valid @RequestBody PedidoDeCadastro pedido) {
        return contas.cadastrar(pedido);
    }

    @PostMapping("/login")
    public TokenDeAcesso entrar(@Valid @RequestBody PedidoDeLogin pedido) {
        return contas.entrar(pedido);
    }

    /** O filtro de segurança já conferiu o token; aqui o usuário chega pronto. */
    @GetMapping("/eu")
    public ContaDto eu(UsuarioLogado eu) {
        return contas.buscar(eu.id());
    }
}
