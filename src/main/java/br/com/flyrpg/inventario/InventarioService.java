package br.com.flyrpg.inventario;

import br.com.flyrpg.conteudo.Conteudo;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.conteudo.dto.PedidoDeConteudo;
import br.com.flyrpg.inventario.dto.InventarioDto;
import br.com.flyrpg.inventario.dto.PedidoDeEquipamento;
import br.com.flyrpg.inventario.dto.PedidoDeItem;
import br.com.flyrpg.inventario.dto.PedidoDeItemProprio;
import br.com.flyrpg.inventario.dto.PedidoDeUso;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Bolsa;
import br.com.flyrpg.regras.dnd5e.Carga;
import br.com.flyrpg.regras.dnd5e.Equipamento;
import br.com.flyrpg.regras.dnd5e.Equipamento.Peca;
import br.com.flyrpg.regras.dnd5e.Ficha;
import br.com.flyrpg.regras.dnd5e.Inventario;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.ItemMagico;
import br.com.flyrpg.regras.dnd5e.ItemNoInventario;
import br.com.flyrpg.regras.dnd5e.Preco;
import br.com.flyrpg.regras.dnd5e.UnidadeDePeso;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Toda mudança segue o mesmo caminho: lê do banco, monta o Inventario das
 * regras, aplica a operação (que confere tudo) e grava o resultado.
 */
@Service
public class InventarioService {

    private static final String ESCUDO = "escudo";

    private final PersonagemService personagens;
    private final ItemGuardadoRepository itens;
    private final ConteudoService conteudos;
    private final CatalogoDeItens catalogo;
    private final ItensDoPersonagem pecas;
    private final CargasDosItens cargas;

    public InventarioService(PersonagemService personagens, ItemGuardadoRepository itens,
                             ConteudoService conteudos, CatalogoDeItens catalogo, ItensDoPersonagem pecas,
                             CargasDosItens cargas) {
        this.personagens = personagens;
        this.itens = itens;
        this.conteudos = conteudos;
        this.catalogo = catalogo;
        this.pecas = pecas;
        this.cargas = cargas;
    }

    @Transactional(readOnly = true)
    public InventarioDto ver(long personagemId, long usuarioId, UnidadeDePeso unidade, boolean regraVariante) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        return mostrar(personagem, carregar(personagem), unidade, regraVariante);
    }

    @Transactional
    public InventarioDto ganhar(long personagemId, long usuarioId, PedidoDeItem pedido) {
        ItemNoInventario item = doCatalogo(pedido.codigo(), pedido.quantidade(), usuarioId);
        return mudar(personagemId, usuarioId, inventario -> inventario.adicionar(item));
    }

    /** Um item inventado na hora: entra no inventário e fica guardado entre os itens da pessoa. */
    @Transactional
    public InventarioDto ganharProprio(long personagemId, long usuarioId, PedidoDeItemProprio pedido) {
        ItemNoInventario item = ItemNoInventario.proprio(pedido.nome().strip(), pedido.peso(), pedido.unidade(),
                pedido.quantidade());
        personagens.doDono(personagemId, usuarioId); // antes de criar qualquer coisa
        Conteudo criado = conteudos.guardar(usuarioId, TipoDeConteudo.ITEM, new PedidoDeConteudo(item.nome(), null,
                Map.of("pesoEmLibras", item.pesoUnitarioEmLibras()), null));
        return mudar(personagemId, usuarioId,
                inventario -> inventario.adicionar(item.comCodigo(criado.getCodigo())));
    }

    @Transactional
    public InventarioDto comprar(long personagemId, long usuarioId, PedidoDeItem pedido) {
        Item item = catalogo.paraGanhar(pedido.codigo(), usuarioId).filter(aVenda -> aVenda.preco() != null)
                .orElseThrow(() -> new RegraVioladaException(List.of(
                        "Esse item não está à venda no catálogo: " + pedido.codigo())));
        return mudar(personagemId, usuarioId, inventario -> inventario.comprar(item, pedido.quantidade()));
    }

    @Transactional
    public InventarioDto remover(long personagemId, long usuarioId, String codigo, int quantidade) {
        return mudar(personagemId, usuarioId, inventario -> inventario.remover(codigo, quantidade));
    }

    /** Troca as moedas da bolsa (o jogador ganhou ou gastou fora da loja). */
    @Transactional
    public InventarioDto trocarMoedas(long personagemId, long usuarioId, Bolsa bolsa) {
        return mudar(personagemId, usuarioId, inventario -> inventario.comBolsa(bolsa));
    }

    /** Paga um preço com o que tem na bolsa, recebendo troco se precisar. */
    @Transactional
    public InventarioDto pagar(long personagemId, long usuarioId, Preco preco) {
        return mudar(personagemId, usuarioId, inventario -> inventario.comBolsa(inventario.bolsa().pagar(preco)));
    }

    @Transactional
    public InventarioDto vestir(long personagemId, long usuarioId, PedidoDeEquipamento pedido) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        if (pedido.armadura() != null) {
            Item armadura = conteudos.item(pedido.armadura(), usuarioId).orElse(null);
            if (armadura != null && (armadura.armadura() == null || armadura.ehEscudo())) {
                throw new RegraVioladaException(List.of("Não é uma armadura: " + pedido.armadura()));
            }
            exigirNoInventario(personagem, pedido.armadura(), armadura == null ? pedido.armadura() : armadura.nome());
        }
        if (pedido.escudo()) {
            exigirNoInventario(personagem, ESCUDO, "Escudo");
        }
        List<Peca> todas = pecas.pecas(personagemId);
        for (Peca peca : todas) {
            if (peca.item().armadura() != null) {
                String codigo = peca.item().codigo();
                boolean veste = peca.item().ehEscudo() ? pedido.escudo() && codigo.equals(ESCUDO)
                        : codigo.equals(pedido.armadura());
                todas = Equipamento.usar(todas, codigo, veste, peca.sintonizada(), classesDe(personagem), personagens.racaDe(personagem));
            }
        }
        return guardarUso(personagem, todas);
    }

    @Transactional
    public InventarioDto usar(long personagemId, long usuarioId, String codigo, PedidoDeUso pedido) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        return guardarUso(personagem, Equipamento.usar(pecas.pecas(personagemId), codigo, pedido.emUso(),
                pedido.sintonizado(), classesDe(personagem), personagens.racaDe(personagem)));
    }

    @Transactional
    public InventarioDto mudarCargas(long personagemId, long usuarioId, String codigo, int restantes) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        cargas.mudar(personagem, codigo, restantes);
        return mostrar(personagem, carregar(personagem), UnidadeDePeso.KG, false);
    }

    private InventarioDto guardarUso(PersonagemDnd5e personagem, List<Peca> depois) {
        Map<String, Peca> porCodigo = depois.stream().collect(Collectors.toMap(p -> p.item().codigo(), p -> p));
        for (ItemGuardado guardado : itens.findByPersonagemIdOrderByIdAsc(personagem.getId())) {
            Peca peca = porCodigo.get(guardado.getCodigo());
            guardado.usar(peca.emUso(), peca.sintonizada());
        }
        limitarPv(personagem);
        return mostrar(personagem, carregar(personagem), UnidadeDePeso.KG, false);
    }

    private static Set<String> classesDe(PersonagemDnd5e personagem) {
        return personagem.getClasses().stream().map(c -> c.classe().codigo()).collect(Collectors.toSet());
    }

    private void limitarPv(PersonagemDnd5e personagem) {
        personagem.limitarPv(personagem.getCondicoes().pvMaximoCom(personagens.calcularFicha(personagem).pvMaximo()));
    }

    /** Troca um pacote pelas coisas que vêm dentro. */
    @Transactional
    public InventarioDto abrirPacote(long personagemId, long usuarioId, String codigo) {
        personagens.doDono(personagemId, usuarioId);
        CatalogoDeItens.Achado pacote = catalogo.emUso(List.of(codigo)).get(codigo);
        if (pacote == null || pacote.item().conteudo().isEmpty()) {
            throw new RegraVioladaException(List.of("Esse item não tem nada dentro para tirar"));
        }
        return mudar(personagemId, usuarioId, inventario -> {
            Inventario depois = inventario.remover(codigo, 1);
            for (Item.Contido contido : pacote.item().conteudo()) {
                depois = depois.adicionar(doCatalogo(contido.codigo(), contido.quantidade(), usuarioId));
            }
            return depois;
        });
    }

    /**
     * O mestre entrega um tesouro a um personagem da mesa. Quem chama já conferiu que o mestre pode.
     * Devolve o que foi entregue, em texto, para o registro do tesouro.
     *
     * @param quemEntrega os itens podem ser do SRD ou dos que esta pessoa vê
     */
    @Transactional
    public String receberTesouro(long quemEntrega, PersonagemDnd5e personagem, Bolsa moedas, List<PedidoDeItem> pedidos) {
        Inventario inventario = carregar(personagem);
        List<String> partes = new java.util.ArrayList<>();
        if (moedas.totalDeMoedas() > 0) {
            inventario = inventario.comBolsa(inventario.bolsa().mais(moedas));
            partes.add(moedas.escrita());
        }
        for (PedidoDeItem pedido : pedidos) {
            ItemNoInventario item = doCatalogo(pedido.codigo(), pedido.quantidade(), quemEntrega);
            inventario = inventario.adicionar(item);
            partes.add(pedido.quantidade() + "× " + item.nome());
        }
        guardar(personagem, inventario);
        return String.join(", ", partes);
    }

    /** Itens saindo ou chegando de fora do inventário. As cargas já gastas vão junto. */
    public record Lote(ItemNoInventario item, int cargasGastas) {
    }

    /** Tira do personagem para pôr em outro lugar (o baú, a loja). Quem chama já conferiu que a pessoa pode. */
    @Transactional
    public Lote entregar(PersonagemDnd5e personagem, String codigo, int quantidade) {
        ItemGuardado guardado = itens.findByPersonagemIdOrderByIdAsc(personagem.getId()).stream()
                .filter(i -> i.getCodigo().equals(codigo)).findFirst().orElse(null);
        Inventario antes = carregar(personagem);
        Inventario depois = antes.remover(codigo, quantidade); // confere se tem
        int vao = parteDasCargas(guardado.getCargasGastas(), quantidade, guardado.getQuantidade());
        guardado.passarCargas(-vao);
        guardar(personagem, depois);
        return new Lote(antes.item(codigo).orElseThrow().comQuantidade(quantidade), vao);
    }

    @Transactional
    public void receber(PersonagemDnd5e personagem, Lote lote) {
        guardar(personagem, carregar(personagem).adicionar(lote.item()));
        itens.flush();
        itens.findByPersonagemIdOrderByIdAsc(personagem.getId()).stream()
                .filter(i -> i.getCodigo().equals(lote.item().codigo())).forEach(i -> i.passarCargas(lote.cargasGastas()));
    }

    /** Quando só uma parte das unidades sai, as cargas gastas saem na mesma proporção, com o resto indo junto. */
    public static int parteDasCargas(int gastas, int saem, int tinha) {
        return Math.ceilDiv(gastas * saem, tinha);
    }

    /** O que o personagem carrega. Quem chama já conferiu que a pessoa pode ver. */
    @Transactional(readOnly = true)
    public Inventario doPersonagem(PersonagemDnd5e personagem) {
        return carregar(personagem);
    }

    private InventarioDto mudar(long personagemId, long usuarioId, UnaryOperator<Inventario> operacao) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        Inventario depois = operacao.apply(carregar(personagem));
        guardar(personagem, depois);
        return mostrar(personagem, depois, UnidadeDePeso.KG, false);
    }

    private Inventario carregar(PersonagemDnd5e personagem) {
        List<ItemNoInventario> daMochila = itens.findByPersonagemIdOrderByIdAsc(personagem.getId()).stream()
                .map(ItemGuardado::paraRegras)
                .toList();
        return new Inventario(daMochila, personagem.getBolsa());
    }

    /** Deixa o banco igual ao Inventario novo: atualiza, cria ou apaga cada linha. */
    private void guardar(PersonagemDnd5e personagem, Inventario novo) {
        Map<String, ItemGuardado> noBanco = new HashMap<>();
        for (ItemGuardado guardado : itens.findByPersonagemIdOrderByIdAsc(personagem.getId())) {
            noBanco.put(guardado.getCodigo(), guardado);
        }
        for (ItemNoInventario item : novo.itens()) {
            ItemGuardado existente = noBanco.remove(item.codigo());
            if (existente == null) {
                itens.save(new ItemGuardado(personagem.getId(), item));
            } else {
                existente.atualizar(item);
            }
        }
        itens.deleteAll(noBanco.values()); // os que sobraram saíram do inventário
        personagem.guardarNaBolsa(novo.bolsa());
        // Quem largou o amuleto que estava usando perde o que ele dava
        if (noBanco.values().stream().anyMatch(ItemGuardado::isEmUso)) {
            itens.flush();
            limitarPv(personagem);
        }
    }

    private ItemNoInventario doCatalogo(String codigo, int quantidade, long usuarioId) {
        return catalogo.paraGanhar(codigo, usuarioId)
                .map(item -> ItemNoInventario.de(item, quantidade))
                .orElseThrow(() -> new RegraVioladaException(List.of("Item não existe no catálogo: " + codigo)));
    }

    private void exigirNoInventario(PersonagemDnd5e personagem, String codigo, String nome) {
        if (carregar(personagem).item(codigo).isEmpty()) {
            throw new RegraVioladaException(List.of(nome + " não está no inventário"));
        }
    }

    private InventarioDto mostrar(PersonagemDnd5e personagem, Inventario inventario, UnidadeDePeso unidade,
                                  boolean regraVariante) {
        Map<String, Peca> porCodigo = pecas.pecas(personagem.getId()).stream()
                .collect(Collectors.toMap(p -> p.item().codigo(), p -> p));
        Map<String, Integer> gastas = itens.findByPersonagemIdOrderByIdAsc(personagem.getId()).stream()
                .collect(Collectors.toMap(ItemGuardado::getCodigo, ItemGuardado::getCargasGastas));
        List<InventarioDto.Linha> linhas = inventario.itens().stream()
                .map(item -> linha(item, porCodigo.get(item.codigo()), gastas.getOrDefault(item.codigo(), 0), unidade))
                .toList();
        Equipamento.Vestido vestido = Equipamento.vestido(List.copyOf(porCodigo.values()));
        int sintonias = (int) porCodigo.values().stream().filter(Peca::sintonizada).count();

        Ficha ficha = personagens.calcularFicha(personagem);
        int forca = ficha.valores().forca();
        Carga carga = inventario.carga(forca, personagens.racaDe(personagem).tamanho(), regraVariante);
        InventarioDto.CargaDto cargaDto = new InventarioDto.CargaDto(carga.estado(),
                unidade.deLibras(carga.capacidadeEmLibras()), unidade.deLibras(carga.limiteDeEmpurrar()),
                unidade.deLibras(carga.cabeAinda()), carga.deslocamentoCom(ficha.deslocamento()),
                carga.desvantagem(), regraVariante);

        double pesoEmLibras = inventario.pesoEmLibras();
        return new InventarioDto(linhas, inventario.bolsa(), inventario.bolsa().valorEmPc(), unidade,
                new InventarioDto.Peso(unidade.deLibras(pesoEmLibras), unidade.formatar(pesoEmLibras)),
                cargaDto, vestido.armadura() == null ? null : vestido.armadura().codigo(), vestido.escudo(),
                new InventarioDto.Sintonias(sintonias, Equipamento.SINTONIAS_MAXIMAS));
    }

    private static InventarioDto.Linha linha(ItemNoInventario item, Peca peca, int gastas, UnidadeDePeso unidade) {
        Item doCatalogo = peca.item();
        return new InventarioDto.Linha(item.codigo(), item.nome(), item.categoria(), item.quantidade(),
                unidade.deLibras(item.pesoUnitarioEmLibras()), unidade.deLibras(item.pesoTotalEmLibras()),
                peca.emUso(), peca.usavel(), peca.sintonizada(), doCatalogo.grupo(), doCatalogo.descricao(),
                doCatalogo.magico(), peca.efeitos(), !doCatalogo.conteudo().isEmpty(),
                cargas(doCatalogo, item.quantidade(), gastas));
    }

    private static InventarioDto.CargasDto cargas(Item item, int quantidade, int gastas) {
        ItemMagico.Cargas cargas = item.magico() == null ? null : item.magico().cargas();
        if (cargas == null) {
            return null;
        }
        int total = cargas.total() * quantidade;
        return new InventarioDto.CargasDto(Math.max(0, total - gastas), total, cargas.recarga());
    }
}
