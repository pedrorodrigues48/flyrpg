package br.com.flyrpg.inventario;

import br.com.flyrpg.conteudo.Conteudo;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.conteudo.dto.PedidoDeConteudo;
import br.com.flyrpg.inventario.dto.InventarioDto;
import br.com.flyrpg.inventario.dto.PedidoDeEquipamento;
import br.com.flyrpg.inventario.dto.PedidoDeItem;
import br.com.flyrpg.inventario.dto.PedidoDeItemProprio;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.regras.dnd5e.Armadura;
import br.com.flyrpg.regras.dnd5e.Bolsa;
import br.com.flyrpg.regras.dnd5e.Moeda;
import br.com.flyrpg.regras.dnd5e.Carga;
import br.com.flyrpg.regras.dnd5e.Inventario;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.ItemNoInventario;
import br.com.flyrpg.regras.dnd5e.Preco;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.TipoDeArmadura;
import br.com.flyrpg.regras.dnd5e.UnidadeDePeso;
import br.com.flyrpg.regras.dnd5e.srd.Armaduras;
import br.com.flyrpg.regras.dnd5e.srd.Equipamentos;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Toda mudança segue o mesmo caminho: lê do banco, monta o Inventario das
 * regras, aplica a operação (que confere tudo) e grava o resultado.
 */
@Service
public class InventarioService {

    private final PersonagemService personagens;
    private final ItemGuardadoRepository itens;
    private final ConteudoService conteudos;

    public InventarioService(PersonagemService personagens, ItemGuardadoRepository itens,
                             ConteudoService conteudos) {
        this.personagens = personagens;
        this.itens = itens;
        this.conteudos = conteudos;
    }

    @Transactional(readOnly = true)
    public InventarioDto ver(long personagemId, long usuarioId, UnidadeDePeso unidade, boolean regraVariante) {
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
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
        Item item = Equipamentos.porCodigo(pedido.codigo())
                .or(() -> conteudos.item(pedido.codigo(), usuarioId).filter(proprio -> proprio.preco() != null))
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
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
        Inventario inventario = carregar(personagem);
        if (pedido.armadura() != null) {
            Armadura armadura = Armaduras.porCodigo(pedido.armadura())
                    .filter(encontrada -> encontrada.tipo() != TipoDeArmadura.ESCUDO)
                    .orElseThrow(() -> new RegraVioladaException(List.of("Não é uma armadura: " + pedido.armadura())));
            exigirNoInventario(inventario, armadura);
        }
        if (pedido.escudo()) {
            exigirNoInventario(inventario, Armaduras.ESCUDO_SIMPLES);
        }
        personagem.vestir(pedido.armadura(), pedido.escudo());
        return mostrar(personagem, inventario, UnidadeDePeso.KG, false);
    }

    /**
     * O mestre entrega um tesouro a um personagem da mesa. Quem chama já conferiu que o mestre pode.
     * Devolve o que foi entregue, em texto, para o registro do tesouro.
     *
     * @param quemEntrega os itens podem ser do SRD ou dos que esta pessoa vê
     */
    @Transactional
    public String receberTesouro(long quemEntrega, Personagem personagem, Bolsa moedas, List<PedidoDeItem> pedidos) {
        Inventario inventario = carregar(personagem);
        List<String> partes = new java.util.ArrayList<>();
        for (Moeda moeda : Moeda.values()) {
            if (moedas.quantidade(moeda) > 0) {
                inventario = inventario.comBolsa(inventario.bolsa().adicionar(moeda, moedas.quantidade(moeda)));
                partes.add(moedas.quantidade(moeda) + " " + moeda.name().toLowerCase());
            }
        }
        for (PedidoDeItem pedido : pedidos) {
            ItemNoInventario item = doCatalogo(pedido.codigo(), pedido.quantidade(), quemEntrega);
            inventario = inventario.adicionar(item);
            partes.add(pedido.quantidade() + "× " + item.nome());
        }
        guardar(personagem, inventario);
        return String.join(", ", partes);
    }

    private InventarioDto mudar(long personagemId, long usuarioId, UnaryOperator<Inventario> operacao) {
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
        Inventario depois = operacao.apply(carregar(personagem));
        guardar(personagem, depois);
        return mostrar(personagem, depois, UnidadeDePeso.KG, false);
    }

    private Inventario carregar(Personagem personagem) {
        List<ItemNoInventario> daMochila = itens.findByPersonagemIdOrderByIdAsc(personagem.getId()).stream()
                .map(ItemGuardado::paraRegras)
                .toList();
        return new Inventario(daMochila, personagem.getBolsa());
    }

    /** Deixa o banco igual ao Inventario novo: atualiza, cria ou apaga cada linha. */
    private void guardar(Personagem personagem, Inventario novo) {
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

        // Quem largou a armadura (ou o escudo) deixa de estar vestindo
        boolean aindaTemArmadura = personagem.getArmaduraVestida() != null
                && novo.item(personagem.getArmaduraVestida()).isPresent();
        boolean aindaTemEscudo = personagem.isComEscudo() && novo.item(Armaduras.ESCUDO_SIMPLES.codigo()).isPresent();
        personagem.vestir(aindaTemArmadura ? personagem.getArmaduraVestida() : null, aindaTemEscudo);
    }

    private ItemNoInventario doCatalogo(String codigo, int quantidade, long usuarioId) {
        return Equipamentos.porCodigo(codigo)
                .map(item -> ItemNoInventario.de(item, quantidade))
                .or(() -> Armaduras.porCodigo(codigo)
                        .map(armadura -> ItemNoInventario.de(armadura).comQuantidade(quantidade)))
                .or(() -> conteudos.item(codigo, usuarioId).map(item -> ItemNoInventario.de(item, quantidade)))
                .orElseThrow(() -> new RegraVioladaException(List.of("Item não existe no catálogo: " + codigo)));
    }

    private static void exigirNoInventario(Inventario inventario, Armadura armadura) {
        if (inventario.item(armadura.codigo()).isEmpty()) {
            throw new RegraVioladaException(List.of(armadura.nome() + " não está no inventário"));
        }
    }

    private InventarioDto mostrar(Personagem personagem, Inventario inventario, UnidadeDePeso unidade,
                                  boolean regraVariante) {
        List<InventarioDto.Linha> linhas = inventario.itens().stream()
                .map(item -> new InventarioDto.Linha(item.codigo(), item.nome(), item.categoria(), item.quantidade(),
                        unidade.deLibras(item.pesoUnitarioEmLibras()), unidade.deLibras(item.pesoTotalEmLibras()),
                        item.codigo().equals(personagem.getArmaduraVestida())
                                || (personagem.isComEscudo() && item.codigo().equals(Armaduras.ESCUDO_SIMPLES.codigo()))))
                .toList();

        int forca = personagem.getAtributos().forca();
        Carga carga = inventario.carga(forca, personagem.getRaca().tamanho(), regraVariante);
        int deslocamentoDaFicha = personagens.calcularFicha(personagem).deslocamento();
        InventarioDto.CargaDto cargaDto = new InventarioDto.CargaDto(carga.estado(),
                unidade.deLibras(carga.capacidadeEmLibras()), unidade.deLibras(carga.limiteDeEmpurrar()),
                unidade.deLibras(carga.cabeAinda()), carga.deslocamentoCom(deslocamentoDaFicha),
                carga.desvantagem(), regraVariante);

        double pesoEmLibras = inventario.pesoEmLibras();
        return new InventarioDto(linhas, inventario.bolsa(), inventario.bolsa().valorEmPc(), unidade,
                new InventarioDto.Peso(unidade.deLibras(pesoEmLibras), unidade.formatar(pesoEmLibras)),
                cargaDto, personagem.getArmaduraVestida(), personagem.isComEscudo());
    }
}
