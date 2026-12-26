package br.com.flyrpg.ataque;

import br.com.flyrpg.ataque.dto.AtaqueRoladoDto;
import br.com.flyrpg.ataque.dto.AtaquesDto;
import br.com.flyrpg.ataque.dto.PedidoDeAtaque;
import br.com.flyrpg.ataque.dto.PedidoDeDestruicao;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.dados.Modo;
import br.com.flyrpg.dados.RolagemService;
import br.com.flyrpg.dados.dto.RolagemDto;
import br.com.flyrpg.inventario.ItensDoPersonagem;
import br.com.flyrpg.magia.MagiaService;
import br.com.flyrpg.personagem.FonteDasCaracteristicas;
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Ataque;
import br.com.flyrpg.regras.dnd5e.CalculadoraDeAtaques;
import br.com.flyrpg.regras.dnd5e.CalculadoraDeAtaques.ArmaCarregada;
import br.com.flyrpg.regras.dnd5e.Caracteristica.QuandoDoExtra;
import br.com.flyrpg.regras.dnd5e.CaracteristicasDoPersonagem.Extra;
import br.com.flyrpg.regras.dnd5e.Condicoes;
import br.com.flyrpg.regras.dnd5e.Dano;
import br.com.flyrpg.regras.dnd5e.DestruicaoDivina;
import br.com.flyrpg.regras.dnd5e.Equipamento.Peca;
import br.com.flyrpg.regras.dnd5e.Espacos;
import br.com.flyrpg.regras.dnd5e.Item;
import br.com.flyrpg.regras.dnd5e.MagiasDoPersonagem;
import br.com.flyrpg.regras.dnd5e.TipoDeEfeito;
import br.com.flyrpg.regras.dnd5e.srd.Treinos;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Junta as armas do inventário com as contas da ficha e rola o ataque e o dano. */
@Service
public class AtaqueService {

    private final PersonagemService personagens;
    private final ItensDoPersonagem itens;
    private final RolagemService rolagens;
    private final CalculadoraDeAtaques calculadora;
    private final FonteDasCaracteristicas caracteristicas;
    private final MagiaService magias;

    public AtaqueService(PersonagemService personagens, ItensDoPersonagem itens, RolagemService rolagens,
                         CalculadoraDeAtaques calculadora, FonteDasCaracteristicas caracteristicas, MagiaService magias) {
        this.personagens = personagens;
        this.itens = itens;
        this.rolagens = rolagens;
        this.calculadora = calculadora;
        this.caracteristicas = caracteristicas;
        this.magias = magias;
    }

    @Transactional(readOnly = true)
    public AtaquesDto ver(long personagemId, long usuarioId) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        Condicoes condicoes = personagem.getCondicoes();
        List<Extra> extras = caracteristicas.de(personagem).danosExtras();
        List<AtaquesDto.AtaqueDto> ataques = calcular(personagem).stream()
                .map(a -> AtaquesDto.AtaqueDto.de(a, modo(condicoes, a, Modo.NORMAL, false), extrasDe(a, extras), jeitosDaDestruicao(a)))
                .toList();
        return new AtaquesDto(calculadora.ataquesPorAcao(personagens.dadosDaFicha(personagem)), condicoes.modoDeAtaque(),
                condicoes.incapacitado(), ataques, espacosDaDestruicao(personagem));
    }

    private List<AtaquesDto.EspacoDaDestruicao> espacosDaDestruicao(PersonagemDnd5e personagem) {
        MagiasDoPersonagem dele = magias.doPersonagem(personagem).orElse(null);
        if (dele == null || !temDestruicaoDivina(personagem)) {
            return null;
        }
        return Stream.concat(espacos(dele.espacos(), false), espacos(dele.pacto(), true)).toList();
    }

    private static List<Ataque.Jeito> jeitosDaDestruicao(Ataque ataque) {
        return ataque.formas().stream().filter(f -> CalculadoraDeAtaques.serve(QuandoDoExtra.CORPO_A_CORPO, ataque, f))
                .map(Ataque.Forma::jeito).toList();
    }

    private static Stream<AtaquesDto.EspacoDaDestruicao> espacos(Espacos espacos, boolean dePacto) {
        return IntStream.rangeClosed(1, espacos.circuloMaisAlto()).filter(c -> espacos.disponiveisNo(c) > 0)
                .mapToObj(c -> new AtaquesDto.EspacoDaDestruicao(c, dePacto, espacos.disponiveisNo(c),
                        DestruicaoDivina.dano(c, false, false)));
    }

    private boolean temDestruicaoDivina(PersonagemDnd5e personagem) {
        return caracteristicas.de(personagem).ganhas().stream().anyMatch(g -> g.chave().equals(DestruicaoDivina.CHAVE));
    }

    /** Regra: o Paladino decide depois de ver que acertou. Gasta o espaço e rola o dano radiante. */
    @Transactional
    public RolagemDto destruicaoDivina(long personagemId, long usuarioId, String codigo, PedidoDeDestruicao pedido) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        if (!temDestruicaoDivina(personagem)) {
            throw new RegraVioladaException(List.of("Destruição Divina é do Paladino, a partir do 2º nível"));
        }
        if (personagem.getCondicoes().incapacitado()) {
            throw new RegraVioladaException(List.of("Quem está incapacitado não pode atacar"));
        }
        Ataque ataque = achar(personagem, codigo);
        if (!jeitosDaDestruicao(ataque).contains(forma(ataque, pedido.jeito()).jeito())) {
            throw new RegraVioladaException(List.of("Destruição Divina pede um acerto com arma corpo a corpo"));
        }
        MagiasDoPersonagem dele = magias.doPersonagem(personagem).orElseThrow();
        magias.guardarGastos(personagem, pedido.dePacto() ? dele.comPacto(dele.pacto().gastar(pedido.circulo()))
                : dele.comEspacos(dele.espacos().gastar(pedido.circulo())));
        return rolagens.rolar(usuarioId, personagemId, "Destruição Divina: " + ataque.nome(),
                DestruicaoDivina.dano(pedido.circulo(), pedido.mortoVivoOuInfero(), pedido.critico()), Modo.NORMAL);
    }

    private Ataque achar(PersonagemDnd5e personagem, String codigo) {
        return calcular(personagem).stream().filter(a -> a.codigo().equals(codigo)).findFirst()
                .orElseThrow(() -> new NaoEncontradoException("Essa arma não está no inventário"));
    }

    private static Ataque.Forma forma(Ataque ataque, Ataque.Jeito jeito) {
        return jeito == null ? ataque.formas().getFirst() : ataque.forma(jeito)
                .orElseThrow(() -> new RegraVioladaException(List.of("Não dá para atacar desse jeito com " + ataque.nome())));
    }

    @Transactional
    public AtaqueRoladoDto rolar(long personagemId, long usuarioId, String codigo, PedidoDeAtaque pedido) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        Condicoes condicoes = personagem.getCondicoes();
        if (condicoes.incapacitado()) {
            throw new RegraVioladaException(List.of("Quem está incapacitado não pode atacar"));
        }
        Ataque ataque = achar(personagem, codigo);
        Ataque.Forma forma = forma(ataque, pedido.jeito());
        if (pedido.segundaMao() && forma.danoSegundaMao() == null) {
            throw new RegraVioladaException(List.of("O ataque com a segunda mão pede uma arma leve"));
        }
        if (pedido.longe() && forma.alcanceLongo() == null) {
            throw new RegraVioladaException(List.of(ataque.nome() + " não tem alcance longo"));
        }

        List<Extra> extras = extrasPedidos(personagem, ataque, forma, pedido.extras());

        RolagemDto d20 = rolagens.rolar(usuarioId, personagemId, "Ataque: " + ataque.nome(),
                Dano.somar("1d20", forma.bonus()), modo(condicoes, ataque, pedido.modo(), pedido.longe()));
        boolean critico = d20.total() - d20.bonus() >= ataque.criticoEm();
        String dano = pedido.segundaMao()
                ? (critico ? forma.danoCriticoSegundaMao() : forma.danoSegundaMao())
                : (critico ? forma.danoCritico() : forma.dano());
        if (d20.umNatural() || dano == null) { // Regra: 1 natural erra sempre
            return new AtaqueRoladoDto(ataque.nome(), d20, null, null, null, false, List.of(), null);
        }
        RolagemDto rolado = Dano.fixo(dano) ? null : rolagens.rolar(usuarioId, personagemId,
                (critico ? "Dano crítico: " : "Dano: ") + ataque.nome(), dano, Modo.NORMAL);
        int daArma = Math.max(0, rolado == null ? Integer.parseInt(dano) : rolado.total());

        List<AtaqueRoladoDto.ExtraRoladoDto> rolados = new ArrayList<>();
        for (Extra extra : extras) {
            String expressao = critico ? Dano.critico(extra.dados()) : extra.dados(); // Regra: o crítico dobra todos os dados
            RolagemDto aMais = Dano.fixo(expressao) ? null
                    : rolagens.rolar(usuarioId, personagemId, extra.nome() + ": " + ataque.nome(), expressao, Modo.NORMAL);
            rolados.add(new AtaqueRoladoDto.ExtraRoladoDto(extra.nome(), aMais,
                    Math.max(0, aMais == null ? Integer.parseInt(expressao) : aMais.total()),
                    extra.regra().tipo() == null ? forma.tipoDeDano() : extra.regra().tipo()));
        }
        int soma = daArma + rolados.stream().mapToInt(AtaqueRoladoDto.ExtraRoladoDto::total).sum();
        return new AtaqueRoladoDto(ataque.nome(), d20, rolado, daArma, forma.tipoDeDano(), critico, rolados, soma);
    }

    /** Os de sempre e os que a pessoa marcou, se cabem neste ataque. */
    private List<Extra> extrasPedidos(PersonagemDnd5e personagem, Ataque ataque, Ataque.Forma forma, List<String> pedidos) {
        List<Extra> todos = caracteristicas.de(personagem).danosExtras();
        for (String chave : pedidos) {
            Extra extra = todos.stream().filter(e -> e.chave().equals(chave)).findFirst()
                    .orElseThrow(() -> new RegraVioladaException(List.of("Você não tem esse dano a mais")));
            if (!CalculadoraDeAtaques.serve(extra.regra().quando(), ataque, forma)) {
                throw new RegraVioladaException(List.of(extra.nome() + " não vale neste ataque"));
            }
        }
        return todos.stream().filter(e -> e.regra().sempre() || pedidos.contains(e.chave()))
                .filter(e -> CalculadoraDeAtaques.serve(e.regra().quando(), ataque, forma)).toList();
    }

    private static List<AtaquesDto.ExtraDto> extrasDe(Ataque ataque, List<Extra> extras) {
        return extras.stream().map(e -> new AtaquesDto.ExtraDto(e.chave(), e.nome(), e.dados(), e.regra().tipo(),
                e.regra().sempre(), ataque.formas().stream()
                        .filter(f -> CalculadoraDeAtaques.serve(e.regra().quando(), ataque, f)).map(Ataque.Forma::jeito).toList()))
                .filter(e -> !e.jeitos().isEmpty()).toList();
    }

    private List<Ataque> calcular(PersonagemDnd5e personagem) {
        List<ArmaCarregada> armas = itens.pecas(personagem.getId()).stream()
                .filter(p -> p.item().arma() != null)
                .map(AtaqueService::carregada)
                .sorted(Comparator.comparing(ArmaCarregada::nome))
                .toList();
        return calculadora.calcular(personagens.dadosDaFicha(personagem),
                Treinos.de(personagem.getClasses(), personagens.racaDe(personagem)), armas);
    }

    private static ArmaCarregada carregada(Peca peca) {
        Item item = peca.item();
        String base = item.magico() == null || item.magico().base() == null ? item.codigo() : item.magico().base();
        return new ArmaCarregada(item.codigo(), item.nome(), base, item.arma(),
                peca.bonusDaArma(TipoDeEfeito.ATAQUE), peca.bonusDaArma(TipoDeEfeito.DANO));
    }

    /** Junta tudo o que dá vantagem ou desvantagem; um de cada já se anulam. */
    private static Modo modo(Condicoes condicoes, Ataque ataque, Modo pedido, boolean longe) {
        return Condicoes.combinar(condicoes.vantagemNoAtaque() || pedido == Modo.VANTAGEM,
                condicoes.desvantagemNoAtaque() || ataque.desvantagem() || longe || pedido == Modo.DESVANTAGEM);
    }
}
