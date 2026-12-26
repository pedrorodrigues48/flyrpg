package br.com.flyrpg.op;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.criacao.dto.PedidoComNome;
import br.com.flyrpg.op.dto.AgenteDto;
import br.com.flyrpg.op.dto.AgenteNaListaDto;
import br.com.flyrpg.op.dto.AgenteProntoDto;
import br.com.flyrpg.op.dto.ArquivoDoAgente;
import br.com.flyrpg.op.dto.AgenteImportadoDto;
import br.com.flyrpg.op.dto.PedidoDeAgente;
import br.com.flyrpg.op.dto.PedidosDoAgente.CondicaoPedida;
import br.com.flyrpg.op.dto.PedidosDoAgente.Conjuracao;
import br.com.flyrpg.op.dto.PedidosDoAgente.Descanso;
import br.com.flyrpg.op.dto.PedidosDoAgente.ItemNovo;
import br.com.flyrpg.op.dto.PedidosDoAgente.MudancaNoItem;
import br.com.flyrpg.op.dto.PedidosDoAgente.MudancaNosRecursos;
import br.com.flyrpg.op.dto.PedidosDoAgente.Prestigio;
import br.com.flyrpg.op.dto.PedidosDoAgente.RolagemDeAtaque;
import br.com.flyrpg.op.dto.PedidosDoAgente.RolagemDeAtributo;
import br.com.flyrpg.op.dto.PedidosDoAgente.RolagemDePericia;
import br.com.flyrpg.op.dto.PreviaDoAgenteDto;
import br.com.flyrpg.op.dto.ResultadosDoAgente.AtaqueDoAgenteRolado;
import br.com.flyrpg.op.dto.ResultadosDoAgente.PericiaRolada;
import br.com.flyrpg.op.dto.ResultadosDoAgente.RitualConjurado;
import br.com.flyrpg.regras.op.Atributo;
import br.com.flyrpg.regras.op.Condicao;
import br.com.flyrpg.regras.op.Pericia;
import br.com.flyrpg.regras.op.SubidaDeNex;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** A ficha do agente. Apagar, o diário e o retrato são os de todo personagem, em /api/personagens. */
@RestController
@RequestMapping("/api/op/agentes")
public class AgenteController {

    private final AgenteService agentes;
    private final RolagemDoAgenteService rolagens;
    private final ArquivoDoAgenteService arquivos;
    private final AgentesProntosService prontos;

    public AgenteController(AgenteService agentes, RolagemDoAgenteService rolagens, ArquivoDoAgenteService arquivos,
                            AgentesProntosService prontos) {
        this.agentes = agentes;
        this.rolagens = rolagens;
        this.arquivos = arquivos;
        this.prontos = prontos;
    }

    @GetMapping
    public List<AgenteNaListaDto> meus(UsuarioLogado eu) {
        return agentes.meus(eu.id());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AgenteDto criar(UsuarioLogado eu, @Valid @RequestBody PedidoDeAgente pedido) {
        return agentes.criar(eu.id(), pedido);
    }

    /** A ficha tomando forma, com o que já foi escolhido. Não grava nada. */
    @PostMapping("/previa")
    public PreviaDoAgenteDto previa(UsuarioLogado eu, @Valid @RequestBody PedidoDeAgente pedido) {
        return agentes.previa(eu.id(), pedido);
    }

    @GetMapping("/prontos")
    public List<AgenteProntoDto> prontos(UsuarioLogado eu) {
        return prontos.listar();
    }

    @PostMapping("/prontos/{codigo}")
    @ResponseStatus(HttpStatus.CREATED)
    public AgenteDto criarPronto(UsuarioLogado eu, @PathVariable String codigo, @RequestBody(required = false) PedidoComNome pedido) {
        return prontos.criar(eu.id(), codigo, pedido == null ? null : pedido.nome());
    }

    /** O corpo é o texto do arquivo. O que não serve mais volta em "avisos". */
    @PostMapping("/importacao")
    @ResponseStatus(HttpStatus.CREATED)
    public AgenteImportadoDto importar(UsuarioLogado eu, @RequestBody(required = false) String arquivo) {
        return arquivos.importar(arquivo, eu.id());
    }

    @GetMapping("/{agenteId}")
    public AgenteDto ver(UsuarioLogado eu, @PathVariable long agenteId) {
        return agentes.ver(agenteId, eu.id());
    }

    @GetMapping("/{agenteId}/exportacao")
    public ArquivoDoAgente exportar(UsuarioLogado eu, @PathVariable long agenteId) {
        return arquivos.exportar(agenteId, eu.id());
    }

    @PostMapping("/{agenteId}/copias")
    @ResponseStatus(HttpStatus.CREATED)
    public AgenteDto duplicar(UsuarioLogado eu, @PathVariable long agenteId, @RequestBody(required = false) PedidoComNome pedido) {
        return arquivos.duplicar(agenteId, eu.id(), pedido == null ? null : pedido.nome());
    }

    @PostMapping("/{agenteId}/recursos")
    public AgenteDto mudarRecursos(UsuarioLogado eu, @PathVariable long agenteId, @Valid @RequestBody MudancaNosRecursos pedido) {
        return agentes.mudarRecursos(agenteId, eu.id(), pedido);
    }

    /** Receber de novo uma condição que piora troca pela pior. */
    @PostMapping("/{agenteId}/condicoes")
    public AgenteDto aplicarCondicao(UsuarioLogado eu, @PathVariable long agenteId, @Valid @RequestBody CondicaoPedida pedido) {
        return agentes.aplicarCondicao(agenteId, eu.id(), pedido.condicao());
    }

    @DeleteMapping("/{agenteId}/condicoes/{condicao}")
    public AgenteDto removerCondicao(UsuarioLogado eu, @PathVariable long agenteId, @PathVariable Condicao condicao) {
        return agentes.removerCondicao(agenteId, eu.id(), condicao);
    }

    @PostMapping("/{agenteId}/descansos")
    public AgenteDto descansar(UsuarioLogado eu, @PathVariable long agenteId, @Valid @RequestBody Descanso pedido) {
        return agentes.descansar(agenteId, eu.id(), pedido);
    }

    @PostMapping("/{agenteId}/itens")
    public AgenteDto porItem(UsuarioLogado eu, @PathVariable long agenteId, @Valid @RequestBody ItemNovo pedido) {
        return agentes.porItem(agenteId, eu.id(), pedido);
    }

    @PatchMapping("/{agenteId}/itens/{item}")
    public AgenteDto mudarItem(UsuarioLogado eu, @PathVariable long agenteId, @PathVariable String item,
                               @Valid @RequestBody MudancaNoItem pedido) {
        return agentes.mudarItem(agenteId, eu.id(), item, pedido);
    }

    @DeleteMapping("/{agenteId}/itens/{item}")
    public AgenteDto tirarItem(UsuarioLogado eu, @PathVariable long agenteId, @PathVariable String item) {
        return agentes.tirarItem(agenteId, eu.id(), item);
    }

    @PutMapping("/{agenteId}/prestigio")
    public AgenteDto mudarPrestigio(UsuarioLogado eu, @PathVariable long agenteId, @Valid @RequestBody Prestigio pedido) {
        return agentes.mudarPrestigio(agenteId, eu.id(), pedido.pontos());
    }

    /** O que dá para escolher no próximo passo, e o que falta para o resto. */
    @GetMapping("/{agenteId}/nex")
    public SubidaDeNex.Opcoes opcoesDoNex(UsuarioLogado eu, @PathVariable long agenteId) {
        return agentes.opcoesDoNex(agenteId, eu.id());
    }

    @PostMapping("/{agenteId}/nex")
    public AgenteDto subir(UsuarioLogado eu, @PathVariable long agenteId, @RequestBody SubidaDeNex.Pedido pedido) {
        return agentes.subir(agenteId, eu.id(), pedido);
    }

    /** Volta as escolhas do último passo. */
    @DeleteMapping("/{agenteId}/nex")
    public AgenteDto desfazerNex(UsuarioLogado eu, @PathVariable long agenteId) {
        return agentes.desfazerNex(agenteId, eu.id());
    }

    @PostMapping("/{agenteId}/atributos/{atributo}/rolagens")
    public PericiaRolada rolarAtributo(UsuarioLogado eu, @PathVariable long agenteId, @PathVariable Atributo atributo,
                                       @Valid @RequestBody RolagemDeAtributo pedido) {
        return rolagens.atributo(agenteId, eu.id(), atributo, pedido);
    }

    @PostMapping("/{agenteId}/pericias/{pericia}/rolagens")
    public PericiaRolada rolarPericia(UsuarioLogado eu, @PathVariable long agenteId, @PathVariable Pericia pericia,
                                      @Valid @RequestBody RolagemDePericia pedido) {
        return rolagens.pericia(agenteId, eu.id(), pericia, pedido);
    }

    @PostMapping("/{agenteId}/ataques")
    public AtaqueDoAgenteRolado atacar(UsuarioLogado eu, @PathVariable long agenteId, @Valid @RequestBody RolagemDeAtaque pedido) {
        return rolagens.atacar(agenteId, eu.id(), pedido);
    }

    @PostMapping("/{agenteId}/rituais/{ritual}/conjuracoes")
    public RitualConjurado conjurar(UsuarioLogado eu, @PathVariable long agenteId, @PathVariable String ritual,
                                    @RequestBody Conjuracao pedido) {
        return rolagens.conjurar(agenteId, eu.id(), ritual, pedido.forma());
    }
}
