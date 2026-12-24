package br.com.flyrpg.conteudo;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.conteudo.dto.ArquivoDeConteudo;
import br.com.flyrpg.conteudo.dto.CampanhaDoConteudoDto;
import br.com.flyrpg.conteudo.dto.ConteudoDto;
import br.com.flyrpg.conteudo.dto.ImportacaoDto;
import br.com.flyrpg.conteudo.dto.PedidoDeConteudo;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

/** O compêndio de quem está logado: o SRD junto com o que a pessoa criou e o das campanhas dela. */
@RestController
@RequestMapping("/api/conteudos")
public class ConteudoController {

    private final ConteudoService conteudos;
    private final LiberacaoService liberacoes;
    private final ArquivoService arquivos;

    public ConteudoController(ConteudoService conteudos, LiberacaoService liberacoes, ArquivoService arquivos) {
        this.conteudos = conteudos;
        this.liberacoes = liberacoes;
        this.arquivos = arquivos;
    }

    @GetMapping
    public List<ConteudoDto> listar(UsuarioLogado eu, @RequestParam TipoDeConteudo tipo) {
        return conteudos.listar(eu.id(), tipo);
    }

    @GetMapping("/{id}")
    public ConteudoDto ver(UsuarioLogado eu, @PathVariable long id) {
        return conteudos.ver(id, eu.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConteudoDto criar(UsuarioLogado eu, @RequestParam TipoDeConteudo tipo,
                             @Valid @RequestBody PedidoDeConteudo pedido) {
        return conteudos.criar(eu.id(), tipo, pedido);
    }

    @PutMapping("/{id}")
    public ConteudoDto editar(UsuarioLogado eu, @PathVariable long id, @Valid @RequestBody PedidoDeConteudo pedido) {
        return conteudos.editar(id, eu.id(), pedido);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void apagar(UsuarioLogado eu, @PathVariable long id) {
        conteudos.apagar(id, eu.id());
    }

    // ---------- Liberar para uma campanha ----------

    /** As minhas campanhas, com a situação deste conteúdo em cada uma. Só o dono. */
    @GetMapping("/{id}/campanhas")
    public List<CampanhaDoConteudoDto> campanhas(UsuarioLogado eu, @PathVariable long id) {
        return liberacoes.campanhasDe(id, eu.id());
    }

    /** Pede para liberar; o mestre aprova. Na campanha em que eu sou o mestre, já libera. */
    @PutMapping("/{id}/campanhas/{campanhaId}")
    public List<CampanhaDoConteudoDto> pedir(UsuarioLogado eu, @PathVariable long id, @PathVariable long campanhaId) {
        return liberacoes.pedir(id, campanhaId, eu.id());
    }

    @DeleteMapping("/{id}/campanhas/{campanhaId}")
    public List<CampanhaDoConteudoDto> retirar(UsuarioLogado eu, @PathVariable long id, @PathVariable long campanhaId) {
        return liberacoes.retirar(id, campanhaId, eu.id());
    }

    // ---------- Importar e exportar ----------

    /** Tudo o que eu criei deste tipo, pronto para importar em outra conta. */
    @GetMapping("/exportacao")
    public ArquivoDeConteudo exportar(UsuarioLogado eu, @RequestParam TipoDeConteudo tipo) {
        return arquivos.exportar(tipo, eu.id());
    }

    @GetMapping("/{id}/exportacao")
    public ArquivoDeConteudo exportarUm(UsuarioLogado eu, @PathVariable long id) {
        return arquivos.exportar(id, eu.id());
    }

    /** Um arquivo de exemplo, com os campos que o tipo aceita. */
    @GetMapping("/modelo")
    public JsonNode modelo(@RequestParam TipoDeConteudo tipo) {
        return arquivos.modelo(tipo);
    }

    /** O corpo é o arquivo como está: assim os erros de escrita dizem a linha. Com qualquer erro, nada entra. */
    @PostMapping("/importacao")
    @ResponseStatus(HttpStatus.CREATED)
    public ImportacaoDto importar(UsuarioLogado eu, @RequestParam TipoDeConteudo tipo, @RequestBody(required = false) String arquivo) {
        return arquivos.importar(tipo, arquivo, eu.id());
    }
}
