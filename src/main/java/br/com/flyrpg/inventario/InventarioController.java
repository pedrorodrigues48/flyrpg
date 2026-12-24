package br.com.flyrpg.inventario;

import br.com.flyrpg.comum.seguranca.UsuarioLogado;
import br.com.flyrpg.inventario.dto.InventarioDto;
import br.com.flyrpg.inventario.dto.PedidoDeCargas;
import br.com.flyrpg.inventario.dto.PedidoDeEquipamento;
import br.com.flyrpg.inventario.dto.PedidoDeItem;
import br.com.flyrpg.inventario.dto.PedidoDeItemProprio;
import br.com.flyrpg.inventario.dto.PedidoDeUso;
import br.com.flyrpg.inventario.dto.PocaoBebidaDto;
import br.com.flyrpg.regras.dnd5e.Bolsa;
import br.com.flyrpg.regras.dnd5e.Preco;
import br.com.flyrpg.regras.dnd5e.UnidadeDePeso;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** O inventário do personagem: itens, moedas, peso, carga e o que está vestindo. */
@RestController
@RequestMapping("/api/personagens/{id}/inventario")
public class InventarioController {

    private final InventarioService inventarios;
    private final PocaoService pocoes;

    public InventarioController(InventarioService inventarios, PocaoService pocoes) {
        this.inventarios = inventarios;
        this.pocoes = pocoes;
    }

    /**
     * @param unidade       KG (padrão) ou LB
     * @param regraVariante usa a regra variante de carga (sobrecarregado com FOR × 5)
     */
    @GetMapping
    public InventarioDto ver(UsuarioLogado eu, @PathVariable long id,
                             @RequestParam(defaultValue = "KG") UnidadeDePeso unidade,
                             @RequestParam(defaultValue = "false") boolean regraVariante) {
        return inventarios.ver(id, eu.id(), unidade, regraVariante);
    }

    /** Ganha um item do SRD (achou, recebeu de presente...). */
    @PostMapping("/itens")
    public InventarioDto ganhar(UsuarioLogado eu, @PathVariable long id, @Valid @RequestBody PedidoDeItem pedido) {
        return inventarios.ganhar(id, eu.id(), pedido);
    }

    @PostMapping("/itens-proprios")
    public InventarioDto ganharProprio(UsuarioLogado eu, @PathVariable long id,
                                       @Valid @RequestBody PedidoDeItemProprio pedido) {
        return inventarios.ganharProprio(id, eu.id(), pedido);
    }

    /** Compra um item do SRD pelo preço do catálogo, pagando com a bolsa. */
    @PostMapping("/compras")
    public InventarioDto comprar(UsuarioLogado eu, @PathVariable long id, @Valid @RequestBody PedidoDeItem pedido) {
        return inventarios.comprar(id, eu.id(), pedido);
    }

    @DeleteMapping("/itens/{codigo}")
    public InventarioDto remover(UsuarioLogado eu, @PathVariable long id, @PathVariable String codigo,
                                 @RequestParam(defaultValue = "1") int quantidade) {
        return inventarios.remover(id, eu.id(), codigo, quantidade);
    }

    /** Deixa a bolsa com estas moedas: { "pc": 0, "pp": 5, "pe": 0, "po": 15, "pl": 0 }. */
    @PutMapping("/moedas")
    public InventarioDto trocarMoedas(UsuarioLogado eu, @PathVariable long id,
                                      @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
                                              examples = @ExampleObject(name = "15 PO e 5 PP",
                                                      value = "{ \"pc\": 0, \"pp\": 5, \"pe\": 0, \"po\": 15, \"pl\": 0 }")))
                                      @RequestBody Bolsa bolsa) {
        return inventarios.trocarMoedas(id, eu.id(), bolsa);
    }

    /** Paga um preço, com troco: { "quantidade": 5, "moeda": "PP" }. */
    @PostMapping("/pagamentos")
    public InventarioDto pagar(UsuarioLogado eu, @PathVariable long id,
                               @io.swagger.v3.oas.annotations.parameters.RequestBody(content = @Content(
                                       examples = @ExampleObject(name = "5 PP",
                                               value = "{ \"quantidade\": 5, \"moeda\": \"PP\" }")))
                               @RequestBody Preco preco) {
        return inventarios.pagar(id, eu.id(), preco);
    }

    /** Veste, empunha ou guarda um item, e faz ou encerra a sintonia. A ficha muda na hora. */
    @PutMapping("/itens/{codigo}/uso")
    public InventarioDto usar(UsuarioLogado eu, @PathVariable long id, @PathVariable String codigo,
                              @RequestBody PedidoDeUso pedido) {
        return inventarios.usar(id, eu.id(), codigo, pedido);
    }

    /** Bebe uma poção que cura: rola, soma no PV e gasta uma. */
    @PostMapping("/itens/{codigo}/beber")
    public PocaoBebidaDto beber(UsuarioLogado eu, @PathVariable long id, @PathVariable String codigo) {
        return pocoes.beber(id, eu.id(), codigo);
    }

    /** Gasta ou acerta as cargas de um item: { "restantes": 5 }. No descanso longo elas voltam sozinhas. */
    @PutMapping("/itens/{codigo}/cargas")
    public InventarioDto mudarCargas(UsuarioLogado eu, @PathVariable long id, @PathVariable String codigo,
                                     @RequestBody PedidoDeCargas pedido) {
        return inventarios.mudarCargas(id, eu.id(), codigo, pedido.restantes());
    }

    /** Tira de um pacote o que vem dentro. */
    @PostMapping("/itens/{codigo}/abrir")
    public InventarioDto abrir(UsuarioLogado eu, @PathVariable long id, @PathVariable String codigo) {
        return inventarios.abrirPacote(id, eu.id(), codigo);
    }

    /** Veste uma armadura e/ou o escudo do inventário. A CA da ficha muda na hora. */
    @PutMapping("/equipamento")
    public InventarioDto vestir(UsuarioLogado eu, @PathVariable long id, @RequestBody PedidoDeEquipamento pedido) {
        return inventarios.vestir(id, eu.id(), pedido);
    }
}
