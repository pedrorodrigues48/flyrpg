package br.com.flyrpg.magia;

import br.com.flyrpg.caracteristica.CaracteristicaService;
import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.conteudo.ConteudoService;
import br.com.flyrpg.dados.Modo;
import br.com.flyrpg.dados.RolagemService;
import br.com.flyrpg.dados.dto.RolagemDto;
import br.com.flyrpg.magia.dto.ConjuracaoDto;
import br.com.flyrpg.magia.dto.MagiaRoladaDto;
import br.com.flyrpg.magia.dto.MagiasDto;
import br.com.flyrpg.magia.dto.PedidoDeConjuracao;
import br.com.flyrpg.magia.dto.PedidoDeMagias;
import br.com.flyrpg.magia.dto.PedidoDeRolagemDaMagia;
import br.com.flyrpg.personagem.FonteDasCaracteristicas;
import br.com.flyrpg.personagem.Personagem;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.personagem.dto.Referencia;
import br.com.flyrpg.regras.dnd5e.Condicoes;
import br.com.flyrpg.regras.dnd5e.Conjuracao;
import br.com.flyrpg.regras.dnd5e.Conjurador;
import br.com.flyrpg.regras.dnd5e.Dano;
import br.com.flyrpg.regras.dnd5e.Espacos;
import br.com.flyrpg.regras.dnd5e.Ficha;
import br.com.flyrpg.regras.dnd5e.Magia;
import br.com.flyrpg.regras.dnd5e.MagiasConcedidas;
import br.com.flyrpg.regras.dnd5e.MagiasDoPersonagem;
import br.com.flyrpg.regras.dnd5e.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.ResultadoDaConjuracao;
import br.com.flyrpg.regras.dnd5e.RolagemDaMagia;
import br.com.flyrpg.regras.dnd5e.TabelaDeEspacos;
import br.com.flyrpg.regras.dnd5e.srd.Conjuracoes;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Escolher magias, conjurar e manter a concentração. Quem confere as regras é o Conjurador. */
@Service
public class MagiaService {

    private final PersonagemService personagens;
    private final MagiaConhecidaRepository conhecidas;
    private final EspacoUsadoRepository espacosUsados;
    private final ConteudoService conteudos;
    private final RolagemService rolagens;
    private final CaracteristicaService caracteristicas;
    private final FonteDasCaracteristicas fonte;

    public MagiaService(PersonagemService personagens, MagiaConhecidaRepository conhecidas,
                        EspacoUsadoRepository espacosUsados, ConteudoService conteudos, RolagemService rolagens,
                        CaracteristicaService caracteristicas, FonteDasCaracteristicas fonte) {
        this.personagens = personagens;
        this.conhecidas = conhecidas;
        this.espacosUsados = espacosUsados;
        this.conteudos = conteudos;
        this.rolagens = rolagens;
        this.caracteristicas = caracteristicas;
        this.fonte = fonte;
    }

    @Transactional(readOnly = true)
    public MagiasDto ver(long personagemId, long usuarioId) {
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
        return mostrar(personagem, conjuracaoDe(personagem), carregar(personagem));
    }

    @Transactional
    public MagiasDto escolher(long personagemId, long usuarioId, PedidoDeMagias pedido) {
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
        Conjuracao conjuracao = conjuracaoDe(personagem);
        MagiasDoPersonagem atual = carregar(personagem);

        MagiasConcedidas concedidas = concedidas(personagem);
        List<String> pedidas = Stream.concat(pedido.truques().stream(), pedido.magias().stream()).toList();
        Map<String, Magia> catalogo = conteudos.magias(pedidas, codigos(atual, concedidas), usuarioId);
        // O que já está sempre preparado não ocupa lugar
        Set<String> semAsDeSempre = pedido.magias().stream().filter(m -> !concedidas.sempre().contains(m))
                .collect(Collectors.toSet());
        MagiasDoPersonagem escolhidas = conjurador(catalogo).escolher(conjuracao, personagem.getNivel(),
                personagens.calcularFicha(personagem).valores(), pedido.truques(), semAsDeSempre, concedidas);
        // Trocar a lista não devolve espaços gastos nem derruba a concentração
        MagiasDoPersonagem depois = escolhidas.comEspacos(atual.espacos());
        if (atual.concentrandoEm() != null) {
            depois = depois.comConcentracaoEm(atual.concentrandoEm());
        }
        guardar(personagem, depois);
        return mostrar(personagem, conjuracao, depois, concedidas, catalogo);
    }

    @Transactional
    public ConjuracaoDto conjurar(long personagemId, long usuarioId, PedidoDeConjuracao pedido) {
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
        Conjuracao conjuracao = conjuracaoDe(personagem);

        exigirQuePodeAgir(personagem);
        MagiasDoPersonagem atual = carregar(personagem);
        MagiasConcedidas concedidas = concedidas(personagem);
        Map<String, Magia> catalogo = conteudos.magias(List.of(pedido.magia()), codigos(atual, concedidas), usuarioId);

        ResultadoDaConjuracao resultado = conjurador(catalogo).conjurar(conjuracao, atual,
                pedido.magia(), pedido.circulo(), pedido.ritual(), concedidas);
        Magia magia = catalogo.get(pedido.magia());
        // Um arcano, ou a invocação que só dá um uso; quem também conhece a magia gasta só o espaço
        if (!pedido.ritual() && !atual.magias().contains(magia.codigo())) {
            fonte.de(personagem).contadorDaMagia(conjuracao.codigoDaClasse(), magia.codigo())
                    .ifPresent(chave -> caracteristicas.gastarComMagia(personagem, chave));
        }
        guardar(personagem, resultado.magias());

        MagiaRoladaDto rolada = magia.temRolagem() && !magia.rolaDepois()
                ? rolar(personagem, usuarioId, conjuracao, magia, resultado.circuloDoEspaco(), pedido.modo()) : null;
        return new ConjuracaoDto(mostrar(personagem, conjuracao, resultado.magias(), concedidas, catalogo), resultado.circuloDoEspaco(),
                referencia(resultado.concentracaoEncerrada()), rolada);
    }

    /** Rola uma magia que já está ativa: não gasta espaço nem muda a concentração. */
    @Transactional
    public MagiaRoladaDto rolar(long personagemId, long usuarioId, String codigo, PedidoDeRolagemDaMagia pedido) {
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
        Conjuracao conjuracao = conjuracaoDe(personagem);
        exigirQuePodeAgir(personagem);
        MagiasDoPersonagem atual = carregar(personagem);
        Magia magia = conteudos.magiasEmUso(codigos(atual, concedidas(personagem))).get(codigo);
        if (magia == null) {
            throw new NaoEncontradoException("Essa magia não está na ficha");
        }
        if (!magia.temRolagem()) {
            throw new RegraVioladaException(List.of(magia.nome() + " não rola nada"));
        }
        if (pedido.circulo() > Math.max(magia.circulo(), atual.espacos().circuloMaisAlto())) {
            throw new RegraVioladaException(List.of("Você não conjura magias de " + pedido.circulo() + "º círculo"));
        }
        return rolar(personagem, usuarioId, conjuracao, magia, pedido.circulo(), pedido.modo());
    }

    private MagiaRoladaDto rolar(Personagem personagem, long usuarioId, Conjuracao conjuracao, Magia magia, int circulo,
                                 Modo modo) {
        Ficha ficha = personagens.calcularFicha(personagem);
        int passos = magia.passos(circulo, personagem.getNivel());
        int vezes = magia.vezes(passos);
        List<MagiaRoladaDto.GolpeDto> golpes = new ArrayList<>();
        for (int i = 1; i <= vezes; i++) {
            String nome = vezes == 1 ? magia.nome() : magia.nome() + " (" + i + " de " + vezes + ")";
            golpes.add(golpe(personagem, ficha, usuarioId, conjuracao, magia, nome, passos, modo));
        }
        return new MagiaRoladaDto(magia.codigo(), magia.nome(),
                magia.salvaguarda() == null ? null : conjuracao.cd(ficha), magia.salvaguarda(),
                golpes);
    }

    /** Como na arma: 20 natural dobra os dados do dano, 1 natural erra e não tem dano. */
    private MagiaRoladaDto.GolpeDto golpe(Personagem personagem, Ficha ficha, long usuarioId, Conjuracao conjuracao,
                                          Magia magia, String nome, int passos, Modo pedido) {
        RolagemDto ataque = null;
        if (magia.ataque() != null) {
            Condicoes condicoes = personagem.getCondicoes();
            Modo modo = Condicoes.combinar(condicoes.vantagemNoAtaque() || pedido == Modo.VANTAGEM,
                    condicoes.desvantagemNoAtaque() || pedido == Modo.DESVANTAGEM);
            int bonus = conjuracao.bonusDeAtaque(ficha);
            ataque = rolagens.rolar(usuarioId, personagem.getId(), "Ataque: " + nome, Dano.somar("1d20", bonus), modo);
            if (ataque.umNatural()) {
                return new MagiaRoladaDto.GolpeDto(ataque, false, List.of());
            }
        }
        boolean critico = ataque != null && ataque.vinteNatural();
        int modificador = ficha.modificador(conjuracao.atributo());
        List<MagiaRoladaDto.ValorDto> valores = new ArrayList<>();
        for (RolagemDaMagia rolagem : magia.rolagens()) {
            boolean dano = rolagem.oQue() == RolagemDaMagia.OQue.DANO;
            String expressao = rolagem.expressao(passos, modificador);
            if (critico && dano) {
                expressao = Dano.critico(expressao);
            }
            RolagemDto rolado = Dano.fixo(expressao) ? null : rolagens.rolar(usuarioId, personagem.getId(),
                    titulo(rolagem.oQue(), critico) + ": " + nome, expressao, Modo.NORMAL);
            int total = Math.max(0, rolado == null ? Integer.parseInt(expressao) : rolado.total());
            boolean metade = dano && magia.salvaguarda() != null
                    && magia.salvaguarda().aoPassar() == Magia.AoPassar.METADE;
            valores.add(new MagiaRoladaDto.ValorDto(rolagem.oQue(), rolagem.tipo(), rolado, total,
                    metade ? total / 2 : null));
        }
        return new MagiaRoladaDto.GolpeDto(ataque, critico, valores);
    }

    private static String titulo(RolagemDaMagia.OQue oQue, boolean critico) {
        return switch (oQue) {
            case DANO -> critico ? "Dano crítico" : "Dano";
            case CURA -> "Cura";
            case PV_TEMPORARIOS -> "PV temporários";
            case PV_MAXIMOS -> "PV máximos";
            case PV_AFETADOS -> "PV afetados";
        };
    }

    private static void exigirQuePodeAgir(Personagem personagem) {
        if (personagem.getCondicoes().incapacitado()) {
            throw new RegraVioladaException(List.of("Quem está incapacitado não pode conjurar"));
        }
    }

    private static Conjurador conjurador(Map<String, Magia> catalogo) {
        return new Conjurador(codigo -> Optional.ofNullable(catalogo.get(codigo)));
    }

    private MagiasConcedidas concedidas(Personagem personagem) {
        return fonte.de(personagem).magias(personagem.getClasse().codigo());
    }

    /** Tudo o que está na ficha, com a magia em que se concentra (pode ter saído da lista). */
    private static Set<String> codigos(MagiasDoPersonagem magias, MagiasConcedidas concedidas) {
        Set<String> todos = new HashSet<>(magias.truques());
        todos.addAll(concedidas.sempre());
        todos.addAll(concedidas.semEspaco());
        todos.addAll(magias.magias());
        magias.concentracao().ifPresent(todos::add);
        return todos;
    }

    @Transactional
    public MagiasDto encerrarConcentracao(long personagemId, long usuarioId) {
        Personagem personagem = personagens.doDono(personagemId, usuarioId);
        MagiasDoPersonagem depois = carregar(personagem).semConcentracao();
        guardar(personagem, depois);
        return mostrar(personagem, conjuracaoDe(personagem), depois);
    }

    /**
     * As magias do personagem como as regras entendem, ou vazio se a classe não conjura.
     * Usado também pelos descansos e pelo dano (que pode derrubar a concentração).
     */
    public Optional<MagiasDoPersonagem> doPersonagem(Personagem personagem) {
        return Conjuracoes.da(personagem.getClasse()).map(conjuracao -> carregar(personagem));
    }

    /** O nome de uma magia que o personagem usava, ou null quando não há código. */
    public Referencia referencia(String codigo) {
        return codigo == null ? null : conteudos.magiasEmUso(Set.of(codigo)).values().stream()
                .map(m -> new Referencia(m.codigo(), m.nome())).findFirst().orElse(null);
    }

    private MagiasDoPersonagem carregar(Personagem personagem) {
        Set<String> truques = new HashSet<>();
        Set<String> magias = new HashSet<>();
        for (MagiaConhecida conhecida : conhecidas.findByChavePersonagemId(personagem.getId())) {
            (conhecida.isTruque() ? truques : magias).add(conhecida.getMagia());
        }

        Espacos cheios = Conjuracoes.da(personagem.getClasse())
                .map(conjuracao -> conjuracao.espacosNo(personagem.getNivel()))
                .orElse(new Espacos(Map.of(), Map.of(), false));
        Map<Integer, Integer> usados = new HashMap<>();
        for (EspacoUsado usado : espacosUsados.findByChavePersonagemId(personagem.getId())) {
            int maximo = cheios.maximoNo(usado.getCirculo());
            if (maximo > 0) {
                // O Bruxo troca o círculo dos espaços ao subir de nível: o gasto não passa do máximo
                usados.put(usado.getCirculo(), Math.min(usado.getUsados(), maximo));
            }
        }
        Espacos espacos = new Espacos(cheios.maximo(), usados, cheios.dePacto());
        return new MagiasDoPersonagem(truques, magias, espacos, personagem.getConcentrandoEm());
    }

    /** Deixa o banco igual ao estado novo: só cria ou apaga o que mudou. */
    public void guardar(Personagem personagem, MagiasDoPersonagem novas) {
        long id = personagem.getId();

        Map<String, MagiaConhecida> noBanco = new HashMap<>();
        conhecidas.findByChavePersonagemId(id).forEach(conhecida -> noBanco.put(conhecida.getMagia(), conhecida));
        novas.truques().forEach(codigo -> manterOuCriar(noBanco, id, codigo, true));
        novas.magias().forEach(codigo -> manterOuCriar(noBanco, id, codigo, false));
        conhecidas.deleteAll(noBanco.values());

        Map<Integer, EspacoUsado> gastosNoBanco = new HashMap<>();
        espacosUsados.findByChavePersonagemId(id).forEach(usado -> gastosNoBanco.put(usado.getCirculo(), usado));
        for (Map.Entry<Integer, Integer> gasto : novas.espacos().usados().entrySet()) {
            if (gasto.getValue() == 0) {
                continue;
            }
            EspacoUsado existente = gastosNoBanco.remove(gasto.getKey());
            if (existente == null) {
                espacosUsados.save(new EspacoUsado(id, gasto.getKey(), gasto.getValue()));
            } else {
                existente.setUsados(gasto.getValue());
            }
        }
        espacosUsados.deleteAll(gastosNoBanco.values());

        personagem.concentrarEm(novas.concentrandoEm());
    }

    private void manterOuCriar(Map<String, MagiaConhecida> noBanco, long personagemId, String codigo, boolean truque) {
        if (noBanco.remove(codigo) == null) {
            conhecidas.save(new MagiaConhecida(personagemId, codigo, truque));
        }
    }

    private static Conjuracao conjuracaoDe(Personagem personagem) {
        return Conjuracoes.da(personagem.getClasse()).orElseThrow(() -> new RegraVioladaException(List.of(
                personagem.getClasse().nome() + " não conjura magias")));
    }

    private MagiasDto mostrar(Personagem personagem, Conjuracao conjuracao, MagiasDoPersonagem magias) {
        MagiasConcedidas concedidas = concedidas(personagem);
        return mostrar(personagem, conjuracao, magias, concedidas, conteudos.magiasEmUso(codigos(magias, concedidas)));
    }

    private MagiasDto mostrar(Personagem personagem, Conjuracao conjuracao, MagiasDoPersonagem magias,
                              MagiasConcedidas concedidas, Map<String, Magia> catalogo) {
        int nivel = personagem.getNivel();
        Ficha ficha = personagens.calcularFicha(personagem);

        List<MagiasDto.EspacoDto> espacos = new ArrayList<>();
        for (int circulo = 1; circulo <= TabelaDeEspacos.CIRCULO_MAXIMO; circulo++) {
            int maximo = magias.espacos().maximoNo(circulo);
            if (maximo > 0) {
                espacos.add(new MagiasDto.EspacoDto(circulo, maximo, magias.espacos().disponiveisNo(circulo)));
            }
        }
        Function<Magia, MagiasDto.MagiaDto> paraDto = magia -> MagiasDto.MagiaDto.de(magia,
                formas(magia, magias.espacos(), nivel, ficha.modificador(conjuracao.atributo())));
        Set<String> deCaracteristica = new HashSet<>(concedidas.sempre());
        concedidas.semEspaco().stream().filter(m -> !magias.magias().contains(m)).forEach(deCaracteristica::add);
        return new MagiasDto(conjuracao.codigoDaClasse(), conjuracao.atributo(),
                conjuracao.cd(ficha), conjuracao.bonusDeAtaque(ficha), conjuracao.prepara(),
                conjuracao.truquesNo(nivel),
                Math.max(0, conjuracao.limiteDeMagias(nivel, ficha.valores()) - concedidas.ocupadas()),
                emOrdem(magias.truques(), catalogo, paraDto), emOrdem(magias.magias().stream().filter(m -> !deCaracteristica.contains(m)).toList(), catalogo, paraDto),
                emOrdem(deCaracteristica, catalogo, paraDto), concedidas.semEspaco().stream().sorted().toList(),
                concedidas.naLista().stream().sorted().toList(),
                espacos, magias.espacos().dePacto(),
                magias.concentracao().map(catalogo::get).map(paraDto).orElse(null));
    }

    /** O que a magia rola no círculo dela e em cada círculo maior que o personagem tem. */
    private static List<MagiasDto.FormaDto> formas(Magia magia, Espacos espacos, int nivel, int modificador) {
        List<MagiasDto.FormaDto> formas = new ArrayList<>();
        for (int circulo = magia.circulo(); circulo <= TabelaDeEspacos.CIRCULO_MAXIMO; circulo++) {
            boolean alcanca = circulo == magia.circulo() || (!magia.truque() && espacos.maximoNo(circulo) > 0);
            if (alcanca && magia.temRolagem()) {
                int passos = magia.passos(circulo, nivel);
                formas.add(new MagiasDto.FormaDto(circulo, magia.vezes(passos), magia.rolagens().stream()
                        .map(r -> new MagiasDto.PrevistaDto(r.oQue(), r.expressao(passos, modificador), r.tipo()))
                        .toList()));
            }
        }
        return formas;
    }

    private static List<MagiasDto.MagiaDto> emOrdem(Collection<String> codigos, Map<String, Magia> catalogo,
                                                    Function<Magia, MagiasDto.MagiaDto> paraDto) {
        return codigos.stream()
                .map(catalogo::get)
                .filter(Objects::nonNull)
                .sorted(Comparator.comparingInt(Magia::circulo).thenComparing(Magia::nome))
                .map(paraDto)
                .toList();
    }
}
