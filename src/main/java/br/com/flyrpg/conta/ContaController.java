package br.com.flyrpg.conta;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.conta.dto.ContaDto;
import br.com.flyrpg.conta.dto.OQueSomeDto;
import br.com.flyrpg.conta.dto.PedidoComSenha;
import br.com.flyrpg.conta.dto.PedidoDeCadastro;
import br.com.flyrpg.conta.dto.PedidoDeLogin;
import br.com.flyrpg.conta.dto.TokenDeAcesso;
import br.com.flyrpg.conta.dto.TrocaDeSenha;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Cadastro, login e a própria conta. Só recebe, valida e repassa pro service. */
@RestController
@RequestMapping("/api/contas")
public class ContaController {

    private final ContaService contas;
    private final MeusDadosService meusDados;
    private final ApagarContaService saida;

    public ContaController(ContaService contas, MeusDadosService meusDados, ApagarContaService saida) {
        this.contas = contas;
        this.meusDados = meusDados;
        this.saida = saida;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContaDto cadastrar(@Valid @RequestBody PedidoDeCadastro pedido) {
        return contas.cadastrar(pedido);
    }

    @PostMapping("/login")
    public TokenDeAcesso entrar(@Valid @RequestBody PedidoDeLogin pedido, HttpServletRequest requisicao) {
        return contas.entrar(pedido, requisicao.getRemoteAddr());
    }

    /** O filtro de segurança já conferiu o token; aqui o usuário chega pronto. */
    @GetMapping("/eu")
    public ContaDto eu(UsuarioLogado eu) {
        return contas.buscar(eu.id());
    }

    /** Derruba os outros logins. A resposta é um token novo, para quem trocou continuar dentro. */
    @PutMapping("/eu/senha")
    public TokenDeAcesso trocarSenha(UsuarioLogado eu, @Valid @RequestBody TrocaDeSenha pedido, HttpServletRequest requisicao) {
        return contas.trocarSenha(eu.id(), pedido, requisicao.getRemoteAddr());
    }

    @GetMapping("/eu/dados")
    public Map<String, Object> baixarMeusDados(UsuarioLogado eu) {
        return meusDados.juntar(eu.id());
    }

    /** Para a pessoa ler antes de apagar a conta. */
    @GetMapping("/eu/o-que-some")
    public OQueSomeDto oQueSome(UsuarioLogado eu) {
        return saida.oQueSome(eu.id());
    }

    @PostMapping("/eu/apagar")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(UsuarioLogado eu, @Valid @RequestBody PedidoComSenha pedido, HttpServletRequest requisicao) {
        saida.apagar(eu.id(), pedido.senha(), requisicao.getRemoteAddr());
    }
}
