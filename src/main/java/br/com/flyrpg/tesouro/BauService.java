package br.com.flyrpg.tesouro;

import br.com.flyrpg.campanha.CampanhaService;
import br.com.flyrpg.inventario.CatalogoDeItens;
import br.com.flyrpg.inventario.InventarioService;
import br.com.flyrpg.inventario.InventarioService.Lote;
import br.com.flyrpg.inventario.dto.PedidoDeItem;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Bolsa;
import br.com.flyrpg.regras.dnd5e.Inventario;
import br.com.flyrpg.regras.dnd5e.ItemNoInventario;
import br.com.flyrpg.tesouro.dto.BauDto;
import br.com.flyrpg.tesouro.dto.PedidoDoBau;
import br.com.flyrpg.regras.Sistema;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * O baú do grupo. O mestre põe o que quiser; cada jogador guarda e pega com o próprio personagem.
 * Tudo entra no registro de tesouros, então a mesa sempre sabe quem pegou o quê.
 */
@Service
public class BauService {

    private final BauRepository baus;
    private final ItemDoBauRepository itens;
    private final CampanhaService campanhas;
    private final InventarioService inventarios;
    private final CatalogoDeItens catalogo;
    private final TesouroService tesouros;

    public BauService(BauRepository baus, ItemDoBauRepository itens, CampanhaService campanhas,
                      InventarioService inventarios, CatalogoDeItens catalogo, TesouroService tesouros) {
        this.baus = baus;
        this.itens = itens;
        this.campanhas = campanhas;
        this.inventarios = inventarios;
        this.catalogo = catalogo;
        this.tesouros = tesouros;
    }

    @Transactional(readOnly = true)
    public BauDto ver(long campanhaId, long usuarioId) {
        campanhas.membroDe(campanhaId, usuarioId, Sistema.DND_5E);
        Bolsa moedas = baus.findById(campanhaId).map(Bau::getMoedas).orElse(Bolsa.VAZIA);
        BauDto.Comigo comigo = campanhas.meuPersonagem(campanhaId, usuarioId).map(PersonagemDnd5e::de).map(p -> {
            Inventario inventario = inventarios.doPersonagem(p);
            return new BauDto.Comigo(p.getNome(), inventario.bolsa(), linhas(inventario.itens()));
        }).orElse(null);
        return new BauDto(moedas, linhas(doBau(campanhaId)), comigo);
    }

    /** O mestre põe um tesouro no baú, do catálogo. */
    @Transactional
    public BauDto colocar(long campanhaId, long usuarioId, PedidoDoBau pedido) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        Bau bau = abrir(campanhaId, pedido);
        List<String> partes = new ArrayList<>();
        for (PedidoDeItem p : pedido.itens()) {
            ItemNoInventario item = catalogo.paraGanhar(p.codigo(), usuarioId).map(i -> ItemNoInventario.de(i, p.quantidade()))
                    .orElseThrow(() -> new RegraVioladaException(List.of("Item não existe no catálogo: " + p.codigo())));
            por(campanhaId, new Lote(item, 0));
            partes.add(escrever(item));
        }
        bau.guardar(bau.getMoedas().mais(pedido.moedas()));
        tesouros.registrarNoBau(campanhaId, pedido.descricao(), escrever(pedido.moedas(), partes));
        return ver(campanhaId, usuarioId);
    }

    @Transactional
    public BauDto guardar(long campanhaId, long usuarioId, PedidoDoBau pedido) {
        PersonagemDnd5e personagem = PersonagemDnd5e.de(campanhas.meuPersonagemParaMudar(campanhaId, usuarioId));
        Bau bau = abrir(campanhaId, pedido);
        List<String> partes = new ArrayList<>();
        for (PedidoDeItem p : pedido.itens()) {
            Lote lote = inventarios.entregar(personagem, p.codigo(), p.quantidade());
            por(campanhaId, lote);
            partes.add(escrever(lote.item()));
        }
        personagem.guardarNaBolsa(personagem.getBolsa().menos(pedido.moedas()));
        bau.guardar(bau.getMoedas().mais(pedido.moedas()));
        tesouros.registrar(campanhaId, personagem, "Guardou no baú", escrever(pedido.moedas(), partes));
        return ver(campanhaId, usuarioId);
    }

    @Transactional
    public BauDto pegar(long campanhaId, long usuarioId, PedidoDoBau pedido) {
        PersonagemDnd5e personagem = PersonagemDnd5e.de(campanhas.meuPersonagemParaMudar(campanhaId, usuarioId));
        Bau bau = abrir(campanhaId, pedido);
        List<String> partes = new ArrayList<>();
        for (PedidoDeItem p : pedido.itens()) {
            Lote lote = tirarItem(campanhaId, p);
            inventarios.receber(personagem, lote);
            partes.add(escrever(lote.item()));
        }
        bau.guardar(bau.getMoedas().menos(pedido.moedas()));
        personagem.guardarNaBolsa(personagem.getBolsa().mais(pedido.moedas()));
        tesouros.registrar(campanhaId, personagem, "Pegou do baú", escrever(pedido.moedas(), partes));
        return ver(campanhaId, usuarioId);
    }

    /** O mestre tira do jogo: o baú foi roubado, ou ele pôs errado. */
    @Transactional
    public BauDto tirar(long campanhaId, long usuarioId, PedidoDoBau pedido) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        Bau bau = abrir(campanhaId, pedido);
        List<String> partes = new ArrayList<>();
        for (PedidoDeItem p : pedido.itens()) {
            partes.add(escrever(tirarItem(campanhaId, p).item()));
        }
        bau.guardar(bau.getMoedas().menos(pedido.moedas()));
        tesouros.registrarNoBau(campanhaId, "O mestre tirou", escrever(pedido.moedas(), partes));
        return ver(campanhaId, usuarioId);
    }

    /** As moedas em partes iguais para os personagens da mesa. O que não divide certo continua no baú. */
    @Transactional
    public BauDto dividir(long campanhaId, long usuarioId) {
        campanhas.doMestre(campanhaId, usuarioId, Sistema.DND_5E);
        List<PersonagemDnd5e> grupo = campanhas.personagensDaMesaParaMudar(campanhaId).stream()
                .map(PersonagemDnd5e::de).toList();
        if (grupo.isEmpty()) {
            throw new RegraVioladaException(List.of("Nenhum jogador escolheu personagem ainda"));
        }
        Bau bau = paraMudar(campanhaId);
        Bolsa parte = bau.getMoedas().parteDe(grupo.size());
        if (parte.totalDeMoedas() == 0) {
            throw new RegraVioladaException(List.of("Não há moedas que deem uma para cada um"));
        }
        for (PersonagemDnd5e personagem : grupo) {
            personagem.guardarNaBolsa(personagem.getBolsa().mais(parte));
            tesouros.registrar(campanhaId, personagem, "Divisão do baú", parte.escrita());
        }
        bau.guardar(bau.getMoedas().menos(parte.vezes(grupo.size())));
        return ver(campanhaId, usuarioId);
    }

    private Bau abrir(long campanhaId, PedidoDoBau pedido) {
        if (pedido.itens().isEmpty() && pedido.moedas().totalDeMoedas() == 0) {
            throw new RegraVioladaException(List.of("Escolha um item ou algumas moedas"));
        }
        return paraMudar(campanhaId);
    }

    private Bau paraMudar(long campanhaId) {
        baus.garantir(campanhaId);
        return baus.paraMudar(campanhaId).orElseThrow();
    }

    private void por(long campanhaId, Lote lote) {
        ItemDoBau linha = itens.findByCampanhaIdAndCodigo(campanhaId, lote.item().codigo()).orElse(null);
        if (linha == null) {
            linha = itens.save(new ItemDoBau(campanhaId, lote.item()));
        } else {
            linha.mudarQuantidade(Math.addExact(linha.getQuantidade(), lote.item().quantidade()));
        }
        linha.passarCargas(lote.cargasGastas());
    }

    private Lote tirarItem(long campanhaId, PedidoDeItem pedido) {
        ItemDoBau linha = itens.findByCampanhaIdAndCodigo(campanhaId, pedido.codigo())
                .orElseThrow(() -> new RegraVioladaException(List.of("Isso não está mais no baú")));
        int tinha = linha.getQuantidade();
        if (pedido.quantidade() > tinha) {
            throw new RegraVioladaException(List.of("Só tem " + tinha + " de " + linha.paraRegras().nome() + " no baú"));
        }
        int cargas = InventarioService.parteDasCargas(linha.getCargasGastas(), pedido.quantidade(), tinha);
        Lote lote = new Lote(linha.paraRegras().comQuantidade(pedido.quantidade()), cargas);
        if (pedido.quantidade() == tinha) {
            itens.delete(linha);
            itens.flush();
        } else {
            linha.mudarQuantidade(tinha - pedido.quantidade());
            linha.passarCargas(-cargas);
        }
        return lote;
    }

    private List<ItemNoInventario> doBau(long campanhaId) {
        return itens.findByCampanhaIdOrderByNomeAscIdAsc(campanhaId).stream().map(ItemDoBau::paraRegras).toList();
    }

    private List<BauDto.Linha> linhas(List<ItemNoInventario> daqui) {
        Map<String, CatalogoDeItens.Achado> achados = catalogo.emUso(daqui.stream().map(ItemNoInventario::codigo).toList());
        return daqui.stream().map(i -> new BauDto.Linha(i.codigo(), i.nome(), i.quantidade(),
                achados.containsKey(i.codigo()) ? achados.get(i.codigo()).item().descricao() : null)).toList();
    }

    private static String escrever(ItemNoInventario item) {
        return item.quantidade() + "× " + item.nome();
    }

    private static String escrever(Bolsa moedas, List<String> itens) {
        List<String> partes = new ArrayList<>(itens);
        if (moedas.totalDeMoedas() > 0) {
            partes.addFirst(moedas.escrita());
        }
        return String.join(", ", partes);
    }
}
