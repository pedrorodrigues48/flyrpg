package br.com.flyrpg.criacao;

import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.criacao.dto.EquipamentoInicialDto;
import br.com.flyrpg.criacao.dto.PedidoDeCriacaoCompleta;
import br.com.flyrpg.inventario.InventarioService;
import br.com.flyrpg.inventario.dto.PedidoDeEquipamento;
import br.com.flyrpg.inventario.dto.PedidoDeItem;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.personagem.dto.PersonagemDto;
import br.com.flyrpg.regras.dnd5e.Bolsa;
import br.com.flyrpg.regras.dnd5e.EquipamentoInicial;
import br.com.flyrpg.regras.dnd5e.EquipamentoInicial.Escolha;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.Item.Contido;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cria o personagem e já entrega o que ele carrega: ou dá tudo certo, ou nada é criado. */
@Service
public class CriacaoService {

    private final PersonagemService personagens;
    private final InventarioService inventarios;
    private final EquipamentosIniciais equipamentos;
    private final ConteudoService conteudos;

    public CriacaoService(PersonagemService personagens, InventarioService inventarios,
                          EquipamentosIniciais equipamentos, ConteudoService conteudos) {
        this.personagens = personagens;
        this.inventarios = inventarios;
        this.equipamentos = equipamentos;
        this.conteudos = conteudos;
    }

    @Transactional
    public PersonagemDto criar(long usuarioId, PedidoDeCriacaoCompleta pedido) {
        PersonagemDto criado = personagens.criar(usuarioId, pedido.personagem());
        if (pedido.equipamento() != null) {
            equipar(usuarioId, criado, pedido.equipamento());
        }
        return criado;
    }

    private void equipar(long usuarioId, PersonagemDto criado, PedidoDeCriacaoCompleta.Equipamento escolhas) {
        List<Contido> itens = new ArrayList<>();
        int po = receber(criado.classe().codigo(), escolhas.classe(), itens)
                + receber(criado.antecedente().codigo(), escolhas.antecedente(), itens);
        inventarios.receberTesouro(usuarioId, personagens.doDono(criado.id(), usuarioId), new Bolsa(0, 0, 0, po, 0),
                itens.stream().map(i -> new PedidoDeItem(i.codigo(), i.quantidade())).toList());
        vestir(usuarioId, criado.id(), itens);
    }

    private int receber(String codigo, List<Escolha> escolhas, List<Contido> itens) {
        EquipamentoInicial inicial = equipamentos.de(codigo).orElse(null);
        if (inicial == null) {
            return 0;
        }
        itens.addAll(inicial.com(escolhas));
        return inicial.po();
    }

    /** Quem ganha armadura já sai com ela no corpo: a CA da ficha fica certa sem mais um passo. */
    private void vestir(long usuarioId, long personagemId, List<Contido> itens) {
        List<Item> armaduras = conteudos.emUso(TipoDeConteudo.ITEM, codigos(itens)).stream()
                .map(c -> conteudos.paraRegra(c, Item.class)).filter(i -> i.armadura() != null).toList();
        if (!armaduras.isEmpty()) {
            String armadura = armaduras.stream().filter(i -> !i.ehEscudo()).map(Item::codigo).findFirst().orElse(null);
            inventarios.vestir(personagemId, usuarioId,
                    new PedidoDeEquipamento(armadura, armaduras.stream().anyMatch(Item::ehEscudo)));
        }
    }

    private static Set<String> codigos(List<Contido> itens) {
        return itens.stream().map(Contido::codigo).collect(Collectors.toSet());
    }

    @Transactional(readOnly = true)
    public EquipamentoInicialDto equipamento(String classeOuAntecedente) {
        EquipamentoInicial inicial = equipamentos.de(classeOuAntecedente)
                .orElseThrow(() -> new NaoEncontradoException("Não tem equipamento inicial para isso"));
        Set<String> citados = new LinkedHashSet<>(codigos(inicial.itens()));
        inicial.escolhas().stream().flatMap(List::stream).forEach(opcao -> {
            citados.addAll(codigos(opcao.itens()));
            if (opcao.livre() != null) {
                citados.addAll(opcao.livre().codigos());
            }
        });
        Map<String, String> nomes = conteudos.emUso(TipoDeConteudo.ITEM, citados).stream()
                .collect(Collectors.toMap(c -> c.getCodigo(), c -> c.getNome()));
        return new EquipamentoInicialDto(inicial, nomes);
    }
}
