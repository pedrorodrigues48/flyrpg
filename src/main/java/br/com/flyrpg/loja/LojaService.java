package br.com.flyrpg.loja;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.campanha.Membro;
import br.com.flyrpg.comum.EventoDaMesa;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.inventario.CatalogoDeItens;
import br.com.flyrpg.inventario.CatalogoDeItens.Achado;
import br.com.flyrpg.inventario.InventarioService;
import br.com.flyrpg.inventario.InventarioService.Lote;
import br.com.flyrpg.loja.dto.LojasDto;
import br.com.flyrpg.loja.dto.PedidoDeCompra;
import br.com.flyrpg.loja.dto.PedidoDeLoja;
import br.com.flyrpg.loja.dto.PedidoDePrateleira;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Bolsa;
import br.com.flyrpg.regras.dnd5e.GrupoDeItem;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.ItemNoInventario;
import br.com.flyrpg.regras.dnd5e.Preco;
import br.com.flyrpg.regras.dnd5e.Revenda;
import br.com.flyrpg.tesouro.TesouroService;
import br.com.flyrpg.regras.Sistema;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** As lojas da campanha: o mestre monta, os personagens compram e vendem com a própria bolsa. */
@Service
public class LojaService {

    /** Com 20 unidades por compra, a conta em cobre ainda cabe num int. */
    private static final long PRECO_MAXIMO_EM_PC = 100_000_000;

    private final LojaRepository lojas;
    private final ItemDaLojaRepository prateleiras;
    private final CampanhaService campanhas;
    private final CatalogoDeItens catalogo;
    private final ConteudoService conteudos;
    private final InventarioService inventarios;
    private final TesouroService tesouros;
    private final ApplicationEventPublisher eventos;

    public LojaService(LojaRepository lojas, ItemDaLojaRepository prateleiras, CampanhaService campanhas,
                       CatalogoDeItens catalogo, ConteudoService conteudos, InventarioService inventarios,
                       TesouroService tesouros, ApplicationEventPublisher eventos) {
        this.lojas = lojas;
        this.prateleiras = prateleiras;
        this.campanhas = campanhas;
        this.catalogo = catalogo;
        this.conteudos = conteudos;
        this.inventarios = inventarios;
        this.tesouros = tesouros;
        this.eventos = eventos;
    }

    /** O jogador só recebe as lojas abertas. */
    @Transactional(readOnly = true)
    public LojasDto ver(long campanhaId, long usuarioId) {
        Membro eu = campanhas.membroDe(campanhaId, usuarioId, Sistema.DND_5E);
        List<Loja> visiveis = lojas.findByCampanhaIdOrderByNomeAscIdAsc(campanhaId).stream()
                .filter(l -> eu.ehMestre() || l.isAberta()).toList();
        List<ItemDaLoja> aVenda = prateleiras.findByLojaIdInOrderByNomeAscIdAsc(visiveis.stream().map(Loja::getId).toList());
        Map<String, Achado> achados = catalogo.emUso(aVenda.stream().map(ItemDaLoja::getCodigo).toList());
        Map<Long, List<ItemDaLoja>> porLoja = aVenda.stream().collect(Collectors.groupingBy(ItemDaLoja::getLojaId));

        PersonagemDnd5e personagem = campanhas.meuPersonagem(campanhaId, usuarioId).map(PersonagemDnd5e::de).orElse(null);
        List<ItemNoInventario> mochila = personagem == null ? List.of() : inventarios.doPersonagem(personagem).itens();
        Map<String, Achado> daMochila = catalogo.emUso(mochila.stream().map(ItemNoInventario::codigo).toList());

        return new LojasDto(visiveis.stream().map(l -> new LojasDto.LojaDto(l.getId(), l.getNome(), l.getDescricao(),
                l.isAberta(), l.getCompraPor(),
                porLoja.getOrDefault(l.getId(), List.of()).stream().map(i -> new LojasDto.Prateleira(i.getId(), i.getCodigo(),
                        i.getNome(), achados.containsKey(i.getCodigo()) ? achados.get(i.getCodigo()).item().descricao() : null,
                        i.getPreco(), i.getEstoque())).toList(),
                vendaveis(mochila, daMochila, l.getCompraPor()))).toList(),
                personagem == null ? null : personagem.getNome(), personagem == null ? null : personagem.getBolsa());
    }

    @Transactional
    public LojasDto criar(long campanhaId, long usuarioId, PedidoDeLoja pedido) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        lojas.save(new Loja(campanhaId, pedido));
        return avisar(campanhaId, usuarioId);
    }

    @Transactional
    public LojasDto editar(long campanhaId, long lojaId, long usuarioId, PedidoDeLoja pedido) {
        doMestre(campanhaId, lojaId, usuarioId).mudar(pedido);
        return avisar(campanhaId, usuarioId);
    }

    @Transactional
    public LojasDto apagar(long campanhaId, long lojaId, long usuarioId) {
        lojas.delete(doMestre(campanhaId, lojaId, usuarioId));
        lojas.flush();
        return avisar(campanhaId, usuarioId);
    }

    /** Põe o item ou muda o preço e o estoque de um que já está lá. */
    @Transactional
    public LojasDto porItem(long campanhaId, long lojaId, long usuarioId, PedidoDePrateleira pedido) {
        doMestre(campanhaId, lojaId, usuarioId);
        ItemDaLoja prateleira = prateleiras.findByLojaIdAndCodigo(lojaId, pedido.codigo()).orElse(null);
        Preco preco = pedido.preco();
        if (prateleira == null) {
            Item item = catalogo.paraGanhar(pedido.codigo(), usuarioId).orElseThrow(() ->
                    new RegraVioladaException(List.of("Item não existe no catálogo: " + pedido.codigo())));
            prateleira = new ItemDaLoja(lojaId, item.codigo(), item.nome());
            preco = preco == null ? item.preco() : preco;
        } else if (preco == null) {
            preco = prateleira.getPreco();
        }
        if (preco == null) {
            throw new RegraVioladaException(List.of(prateleira.getNome() + " não tem preço no catálogo: diga quanto custa"));
        }
        if ((long) preco.quantidade() * preco.moeda().valorEmPc() > PRECO_MAXIMO_EM_PC) {
            throw new RegraVioladaException(List.of("O preço vai até 1.000.000 PO"));
        }
        prateleiras.save(prateleira.vender(preco, pedido.estoque()));
        return avisar(campanhaId, usuarioId);
    }

    /** Enche a loja com um grupo do SRD, pelo preço do catálogo. O que já está lá não muda. */
    @Transactional
    public LojasDto porGrupo(long campanhaId, long lojaId, long usuarioId, GrupoDeItem grupo) {
        doMestre(campanhaId, lojaId, usuarioId);
        var jaTem = prateleiras.findByLojaIdInOrderByNomeAscIdAsc(List.of(lojaId)).stream()
                .map(ItemDaLoja::getCodigo).collect(Collectors.toSet());
        List<Item> novos = conteudos.doSrd(TipoDeConteudo.ITEM).stream().map(c -> conteudos.paraRegra(c, Item.class))
                .filter(i -> i.grupo() == grupo && i.preco() != null).toList();
        if (novos.isEmpty()) {
            throw new RegraVioladaException(List.of("Esse grupo não tem preço no catálogo: ponha um item por vez"));
        }
        novos.stream().filter(i -> !jaTem.contains(i.codigo())).forEach(i ->
                prateleiras.save(new ItemDaLoja(lojaId, i.codigo(), i.nome()).vender(i.preco(), null)));
        return avisar(campanhaId, usuarioId);
    }

    @Transactional
    public LojasDto tirarItem(long campanhaId, long lojaId, long itemId, long usuarioId) {
        doMestre(campanhaId, lojaId, usuarioId);
        prateleiras.findByIdAndLojaId(itemId, lojaId).ifPresent(prateleiras::delete);
        prateleiras.flush();
        return avisar(campanhaId, usuarioId);
    }

    @Transactional
    public LojasDto comprar(long campanhaId, long lojaId, long usuarioId, PedidoDeCompra pedido) {
        PersonagemDnd5e personagem = PersonagemDnd5e.de(campanhas.meuPersonagemParaMudar(campanhaId, usuarioId));
        Loja loja = aberta(campanhaId, lojaId);
        ItemDaLoja prateleira = prateleiras.findByLojaIdAndCodigo(lojaId, pedido.codigo())
                .orElseThrow(() -> new RegraVioladaException(List.of("A loja não vende mais isso")));
        Achado achado = catalogo.emUso(List.of(pedido.codigo())).get(pedido.codigo());
        if (achado == null) {
            throw new RegraVioladaException(List.of("A loja não vende mais isso"));
        }
        prateleira.baixar(pedido.quantidade());
        Preco unitario = prateleira.getPreco();
        Preco total = new Preco(unitario.quantidade() * pedido.quantidade(), unitario.moeda());
        personagem.guardarNaBolsa(personagem.getBolsa().pagar(total));
        inventarios.receber(personagem, new Lote(ItemNoInventario.de(achado.item(), pedido.quantidade()), 0));
        tesouros.registrar(campanhaId, personagem, "Comprou em " + loja.getNome(), pedido.quantidade() + "× "
                + prateleira.getNome() + " por " + total.quantidade() + " " + total.moeda().name().toLowerCase());
        return avisar(campanhaId, usuarioId);
    }

    /** O item vendido sai do jogo: não entra na prateleira. */
    @Transactional
    public LojasDto vender(long campanhaId, long lojaId, long usuarioId, PedidoDeCompra pedido) {
        PersonagemDnd5e personagem = PersonagemDnd5e.de(campanhas.meuPersonagemParaMudar(campanhaId, usuarioId));
        Loja loja = aberta(campanhaId, lojaId);
        Achado achado = catalogo.emUso(List.of(pedido.codigo())).get(pedido.codigo());
        Bolsa unidade = achado == null ? Bolsa.VAZIA : Revenda.paga(achado.item(), loja.getCompraPor());
        if (unidade.totalDeMoedas() == 0) {
            throw new RegraVioladaException(List.of("Esta loja não compra isso"));
        }
        Lote lote = inventarios.entregar(personagem, pedido.codigo(), pedido.quantidade());
        Bolsa total = Bolsa.comValor(unidade.valorEmPc() * pedido.quantidade());
        personagem.guardarNaBolsa(personagem.getBolsa().mais(total));
        tesouros.registrar(campanhaId, personagem, "Vendeu em " + loja.getNome(),
                pedido.quantidade() + "× " + lote.item().nome() + " por " + total.escrita());
        return avisar(campanhaId, usuarioId);
    }

    private static List<LojasDto.Venda> vendaveis(List<ItemNoInventario> mochila, Map<String, Achado> achados, int compraPor) {
        return mochila.stream().filter(i -> achados.containsKey(i.codigo()))
                .map(i -> new LojasDto.Venda(i.codigo(), i.nome(), i.quantidade(),
                        Revenda.paga(achados.get(i.codigo()).item(), compraPor).escrita()))
                .filter(v -> !v.paga().isEmpty()).toList();
    }

    private Loja doMestre(long campanhaId, long lojaId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        return lojas.paraMudar(lojaId, campanhaId).orElseThrow(LojaService::naoEncontrada);
    }

    /** Loja fechada responde como se não existisse. */
    private Loja aberta(long campanhaId, long lojaId) {
        return lojas.paraMudar(lojaId, campanhaId).filter(Loja::isAberta).orElseThrow(LojaService::naoEncontrada);
    }

    private static NaoEncontradoException naoEncontrada() {
        return new NaoEncontradoException("Loja não encontrada");
    }

    private LojasDto avisar(long campanhaId, long usuarioId) {
        eventos.publishEvent(EventoDaMesa.de(campanhaId, "loja"));
        return ver(campanhaId, usuarioId);
    }
}
