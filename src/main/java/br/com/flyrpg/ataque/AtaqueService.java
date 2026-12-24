package br.com.flyrpg.ataque;

import br.com.flyrpg.ataque.dto.AtaqueRoladoDto;
import br.com.flyrpg.ataque.dto.AtaquesDto;
import br.com.flyrpg.ataque.dto.PedidoDeAtaque;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.conteudo.Conteudo;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.conteudo.TipoDeConteudo;
import br.com.flyrpg.dados.Modo;
import br.com.flyrpg.dados.RolagemService;
import br.com.flyrpg.dados.dto.RolagemDto;
import br.com.flyrpg.inventario.InventarioService;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.regras.dnd5e.Ataque;
import br.com.flyrpg.regras.dnd5e.CalculadoraDeAtaques;
import br.com.flyrpg.regras.dnd5e.CalculadoraDeAtaques.ArmaCarregada;
import br.com.flyrpg.regras.dnd5e.CategoriaDeItem;
import br.com.flyrpg.regras.dnd5e.Condicoes;
import br.com.flyrpg.regras.dnd5e.Dano;
import br.com.flyrpg.regras.dnd5e.Efeito;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.ItemNoInventario;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.TipoDeEfeito;
import br.com.flyrpg.regras.dnd5e.srd.Treinos;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Junta as armas do inventário com as contas da ficha e rola o ataque e o dano. */
@Service
public class AtaqueService {

    private final PersonagemService personagens;
    private final InventarioService inventarios;
    private final ConteudoService conteudos;
    private final RolagemService rolagens;
    private final CalculadoraDeAtaques calculadora;

    public AtaqueService(PersonagemService personagens, InventarioService inventarios, ConteudoService conteudos,
                         RolagemService rolagens, CalculadoraDeAtaques calculadora) {
        this.personagens = personagens;
        this.inventarios = inventarios;
        this.conteudos = conteudos;
        this.rolagens = rolagens;
        this.calculadora = calculadora;
    }

    @Transactional(readOnly = true)
    public AtaquesDto ver(long personagemId, long usuarioId) {
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
        Condicoes condicoes = personagem.getCondicoes();
        List<AtaquesDto.AtaqueDto> ataques = calcular(personagem).stream()
                .map(a -> AtaquesDto.AtaqueDto.de(a, modo(condicoes, a, Modo.NORMAL, false)))
                .toList();
        return new AtaquesDto(calculadora.ataquesPorAcao(personagem.dadosDaFicha()), condicoes.modoDeAtaque(),
                condicoes.incapacitado(), ataques);
    }

    @Transactional
    public AtaqueRoladoDto rolar(long personagemId, long usuarioId, String codigo, PedidoDeAtaque pedido) {
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
        Condicoes condicoes = personagem.getCondicoes();
        if (condicoes.incapacitado()) {
            throw new RegraVioladaException(List.of("Quem está incapacitado não pode atacar"));
        }
        Ataque ataque = calcular(personagem).stream().filter(a -> a.codigo().equals(codigo)).findFirst()
                .orElseThrow(() -> new NaoEncontradoException("Essa arma não está no inventário"));
        Ataque.Forma forma = pedido.jeito() == null ? ataque.formas().getFirst()
                : ataque.forma(pedido.jeito()).orElseThrow(() -> new RegraVioladaException(List.of(
                        "Não dá para atacar desse jeito com " + ataque.nome())));
        if (pedido.segundaMao() && forma.danoSegundaMao() == null) {
            throw new RegraVioladaException(List.of("O ataque com a segunda mão pede uma arma leve"));
        }
        if (pedido.longe() && forma.alcanceLongo() == null) {
            throw new RegraVioladaException(List.of(ataque.nome() + " não tem alcance longo"));
        }

        RolagemDto d20 = rolagens.rolar(usuarioId, personagemId, "Ataque: " + ataque.nome(),
                Dano.somar("1d20", forma.bonus()), modo(condicoes, ataque, pedido.modo(), pedido.longe()));
        boolean critico = d20.vinteNatural();
        String dano = pedido.segundaMao()
                ? (critico ? forma.danoCriticoSegundaMao() : forma.danoSegundaMao())
                : (critico ? forma.danoCritico() : forma.dano());
        if (d20.umNatural() || dano == null) { // Regra: 1 natural erra sempre
            return new AtaqueRoladoDto(ataque.nome(), d20, null, null, null, false);
        }
        if (Dano.fixo(dano)) {
            return new AtaqueRoladoDto(ataque.nome(), d20, null, Math.max(0, Integer.parseInt(dano)),
                    forma.tipoDeDano(), critico);
        }
        RolagemDto rolado = rolagens.rolar(usuarioId, personagemId,
                (critico ? "Dano crítico: " : "Dano: ") + ataque.nome(), dano, Modo.NORMAL);
        return new AtaqueRoladoDto(ataque.nome(), d20, rolado, Math.max(0, rolado.total()), forma.tipoDeDano(), critico);
    }

    private List<Ataque> calcular(Personagem personagem) {
        List<String> codigos = inventarios.doPersonagem(personagem).itens().stream()
                .filter(i -> i.categoria() == CategoriaDeItem.ARMA).map(ItemNoInventario::codigo).toList();
        // Uma arma apagada por quem criou continua valendo para quem já tem
        List<ArmaCarregada> armas = conteudos.emUso(TipoDeConteudo.ITEM, codigos).stream()
                .map(this::carregada)
                .filter(a -> a.arma() != null)
                .sorted(Comparator.comparing(ArmaCarregada::nome))
                .toList();
        return calculadora.calcular(personagem.dadosDaFicha(),
                Treinos.de(personagem.getClasse(), personagem.getRaca()), armas);
    }

    private ArmaCarregada carregada(Conteudo conteudo) {
        Item item = conteudos.paraRegra(conteudo, Item.class);
        return new ArmaCarregada(item.codigo(), item.nome(), item.arma(),
                soma(conteudo.getEfeitos(), TipoDeEfeito.ATAQUE), soma(conteudo.getEfeitos(), TipoDeEfeito.DANO));
    }

    private static int soma(List<Efeito> efeitos, TipoDeEfeito tipo) {
        return efeitos.stream().filter(e -> e.tipo() == tipo).mapToInt(Efeito::valor).sum();
    }

    /** Junta tudo o que dá vantagem ou desvantagem; um de cada já se anulam. */
    private static Modo modo(Condicoes condicoes, Ataque ataque, Modo pedido, boolean longe) {
        return Condicoes.combinar(condicoes.vantagemNoAtaque() || pedido == Modo.VANTAGEM,
                condicoes.desvantagemNoAtaque() || ataque.desvantagem() || longe || pedido == Modo.DESVANTAGEM);
    }
}
