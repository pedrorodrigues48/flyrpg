package br.com.flyrpg.tabela;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.tabela.dto.PedidoDeTabela;
import br.com.flyrpg.tabela.dto.TabelaDto;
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

/** Tabelas aleatórias próprias: encontros da estrada, clima, o que tem no bolso do goblin. */
@RestController
@RequestMapping("/api/tabelas")
public class TabelaController {

    private final TabelaService tabelas;

    public TabelaController(TabelaService tabelas) {
        this.tabelas = tabelas;
    }

    @GetMapping
    public List<TabelaDto> listar(UsuarioLogado eu) {
        return tabelas.listar(eu.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TabelaDto criar(UsuarioLogado eu, @Valid @RequestBody PedidoDeTabela pedido) {
        return tabelas.criar(eu.id(), pedido);
    }

    @PutMapping("/{id}")
    public TabelaDto editar(UsuarioLogado eu, @PathVariable long id, @Valid @RequestBody PedidoDeTabela pedido) {
        return tabelas.editar(id, eu.id(), pedido);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(UsuarioLogado eu, @PathVariable long id) {
        tabelas.apagar(id, eu.id());
    }

    @PostMapping("/{id}/sorteio")
    public TabelaAleatoria.Sorteado sortear(UsuarioLogado eu, @PathVariable long id) {
        return tabelas.sortear(id, eu.id());
    }
}
