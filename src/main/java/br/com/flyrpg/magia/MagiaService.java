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
import br.com.flyrpg.personagem.PersonagemDnd5e;
import br.com.flyrpg.personagem.PersonagemService;
import br.com.flyrpg.personagem.dto.Referencia;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.dnd5e.Condicoes;
import br.com.flyrpg.regras.dnd5e.Conjuracao;
import br.com.flyrpg.regras.dnd5e.Conjurador;
import br.com.flyrpg.regras.dnd5e.Dano;
import br.com.flyrpg.regras.dnd5e.Espacos;
import br.com.flyrpg.regras.dnd5e.Ficha;
import br.com.flyrpg.regras.dnd5e.Magia;
import br.com.flyrpg.regras.dnd5e.MagiasConcedidas;
import br.com.flyrpg.regras.dnd5e.MagiasDoPersonagem;
import br.com.flyrpg.regras.dnd5e.Multiclasse;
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
    public MagiasDto ver(long personagemId, long usuarioId, String classe) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        Conjuracao conjuracao = conjuracaoDe(personagem, classe);
        return mostrar(personagem, conjuracao, carregar(personagem, conjuracao));
    }

    @Transactional
    public MagiasDto escolher(long personagemId, long usuarioId, String classe, PedidoDeMagias pedido) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        Conjuracao conjuracao = conjuracaoDe(personagem, classe);
        MagiasDoPersonagem atual = carregar(personagem, conjuracao);

        MagiasConcedidas concedidas = concedidas(personagem, conjuracao);
        List<String> pedidas = Stream.concat(pedido.truques().stream(), pedido.magias().stream()).toList();
        Map<String, Magia> catalogo = conteudos.magias(pedidas, codigos(atual, concedidas), usuarioId);
        // O que já está sempre preparado não ocupa lugar
        Set<String> semAsDeSempre = pedido.magias().stream().filter(m -> !concedidas.sempre().contains(m))
                .collect(Collectors.toSet());
        MagiasDoPersonagem escolhidas = conjurador(catalogo).escolher(conjuracao, nivelEm(personagem, conjuracao),
                personagens.calcularFicha(personagem).valores(), pedido.truques(), semAsDeSempre, concedidas);
        // Trocar a lista não devolve espaços gastos nem derruba a concentração
        MagiasDoPersonagem depois = escolhidas.comEspacos(atual.espacos()).comPacto(atual.pacto());
        if (atual.concentrandoEm() != null) {
            depois = depois.comConcentracaoEm(atual.concentrandoEm());
        }
        guardar(personagem, conjuracao, depois);
        return mostrar(personagem, conjuracao, depois, concedidas, catalogo);
    }

    @Transactional
    public ConjuracaoDto conjurar(long personagemId, long usuarioId, PedidoDeConjuracao pedido) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        Conjuracao conjuracao = conjuracaoDe(personagem, pedido.classe());

        exigirQuePodeAgir(personagem);
        MagiasDoPersonagem atual = carregar(personagem, conjuracao);
        MagiasConcedidas concedidas = concedidas(personagem, conjuracao);
        Map<String, Magia> catalogo = conteudos.magias(List.of(pedido.magia()), codigos(atual, concedidas), usuarioId);

        ResultadoDaConjuracao resultado = conjurador(catalogo).conjurar(conjuracao, atual,
                pedido.magia(), pedido.circulo(), pedido.dePacto(), pedido.ritual(), concedidas);
        Magia magia = catalogo.get(pedido.magia());
        // Um arcano, ou a invocação que só dá um uso; quem também conhece a magia gasta só o espaço
        if (!pedido.ritual() && !atual.magias().contains(magia.codigo())) {
            fonte.de(personagem).contadorDaMagia(conjuracao.codigoDaClasse(), magia.codigo())
                    .ifPresent(chave -> caracteristicas.gastarComMagia(personagem, chave));
        }
        guardarGastos(personagem, resultado.magias());

        MagiaRoladaDto rolada = magia.temRolagem() && !magia.rolaDepois()
                ? rolar(personagem, usuarioId, conjuracao, magia, resultado.circuloDoEspaco(), pedido.modo()) : null;
        return new ConjuracaoDto(mostrar(personagem, conjuracao, resultado.magias(), concedidas, catalogo), resultado.circuloDoEspaco(),
                referencia(resultado.concentracaoEncerrada()), rolada);
    }

    /** Rola uma magia que já está ativa: não gasta espaço nem muda a concentração. */
    @Transactional
    public MagiaRoladaDto rolar(long personagemId, long usuarioId, String codigo, PedidoDeRolagemDaMagia pedido) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        Conjuracao conjuracao = conjuracaoDe(personagem, pedido.classe());
        exigirQuePodeAgir(personagem);
        MagiasDoPersonagem atual = carregar(personagem, conjuracao);
        Magia magia = conteudos.magiasEmUso(codigos(atual, concedidas(personagem, conjuracao))).get(codigo);
        if (magia == null) {
            throw new NaoEncontradoException("Essa magia não está na ficha");
        }
        if (!magia.temRolagem()) {
            throw new RegraVioladaException(List.of(magia.nome() + " não rola nada"));
        }
        if (pedido.circulo() > Math.max(magia.circulo(), atual.circuloMaisAlto())) {
            throw new RegraVioladaException(List.of("Você não conjura magias de " + pedido.circulo() + "º círculo"));
        }
        return rolar(personagem, usuarioId, conjuracao, magia, pedido.circulo(), pedido.modo());
    }

    private MagiaRoladaDto rolar(PersonagemDnd5e personagem, long usuarioId, Conjuracao conjuracao, Magia magia, int circulo,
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
    private MagiaRoladaDto.GolpeDto golpe(PersonagemDnd5e personagem, Ficha ficha, long usuarioId, Conjuracao conjuracao,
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

    private static void exigirQuePodeAgir(PersonagemDnd5e personagem) {
        if (personagem.getCondicoes().incapacitado()) {
            throw new RegraVioladaException(List.of("Quem está incapacitado não pode conjurar"));
        }
    }

    private static Conjurador conjurador(Map<String, Magia> catalogo) {
        return new Conjurador(codigo -> Optional.ofNullable(catalogo.get(codigo)));
    }

    private MagiasConcedidas concedidas(PersonagemDnd5e personagem, Conjuracao conjuracao) {
        return fonte.de(personagem).magias(conjuracao.codigoDaClasse());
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
    public MagiasDto encerrarConcentracao(long personagemId, long usuarioId, String classe) {
        PersonagemDnd5e personagem = personagens.doDono(personagemId, usuarioId);
        Conjuracao conjuracao = conjuracaoDe(personagem, classe);
        MagiasDoPersonagem depois = carregar(personagem, conjuracao).semConcentracao();
        guardarGastos(personagem, depois);
        return mostrar(personagem, conjuracao, depois);
    }

    /**
     * As magias da primeira classe que conjura, ou vazio se nenhuma conjura. Os espaços e a concentração são do
     * personagem inteiro: é o que os descansos e o dano mudam, e guardam com {@link #guardarGastos}.
     */
    public Optional<MagiasDoPersonagem> doPersonagem(PersonagemDnd5e personagem) {
        return conjuracoes(personagem).stream().findFirst().map(conjuracao -> carregar(personagem, conjuracao));
    }

    /** O nome de uma magia que o personagem usava, ou null quando não há código. */
    public Referencia referencia(String codigo) {
        return codigo == null ? null : conteudos.magiasEmUso(Set.of(codigo)).values().stream()
                .map(m -> new Referencia(m.codigo(), m.nome())).findFirst().orElse(null);
    }

    private MagiasDoPersonagem carregar(PersonagemDnd5e personagem, Conjuracao conjuracao) {
        Set<String> truques = new HashSet<>();
        Set<String> magias = new HashSet<>();
        for (MagiaConhecida conhecida : daClasse(personagem, conjuracao)) {
            (conhecida.isTruque() ? truques : magias).add(conhecida.getMagia());
        }
        Multiclasse.EspacosJuntos cheios = Multiclasse.espacos(personagem.getClasses());
        List<EspacoUsado> usados = espacosUsados.findByChavePersonagemId(personagem.getId());
        return new MagiasDoPersonagem(truques, magias, comGastos(cheios.espacos(), usados, cheios.espacos().dePacto()),
                comGastos(cheios.pacto(), usados, true), personagem.getConcentrandoEm());
    }

    private static Espacos comGastos(Espacos cheios, List<EspacoUsado> gastos, boolean dePacto) {
        Map<Integer, Integer> usados = new HashMap<>();
        for (EspacoUsado gasto : gastos) {
            int maximo = cheios.maximoNo(gasto.getChave().circulo());
            if (gasto.getChave().dePacto() == dePacto && maximo > 0) {
                // O Bruxo troca o círculo dos espaços ao subir de nível: o gasto não passa do máximo
                usados.put(gasto.getChave().circulo(), Math.min(gasto.getUsados(), maximo));
            }
        }
        return new Espacos(cheios.maximo(), usados, cheios.dePacto());
    }

    private List<MagiaConhecida> daClasse(PersonagemDnd5e personagem, Conjuracao conjuracao) {
        return conhecidas.findByChavePersonagemIdAndChaveClasse(personagem.getId(), conjuracao.codigoDaClasse());
    }

    /** Deixa o banco igual ao estado novo: só cria ou apaga o que mudou. */
    private void guardar(PersonagemDnd5e personagem, Conjuracao conjuracao, MagiasDoPersonagem novas) {
        Map<String, MagiaConhecida> noBanco = new HashMap<>();
        daClasse(personagem, conjuracao).forEach(conhecida -> noBanco.put(conhecida.getMagia(), conhecida));
        novas.truques().forEach(codigo -> manterOuCriar(noBanco, personagem, conjuracao, codigo, true));
        novas.magias().forEach(codigo -> manterOuCriar(noBanco, personagem, conjuracao, codigo, false));
        conhecidas.deleteAll(noBanco.values());
        guardarGastos(personagem, novas);
    }

    /** Guarda os espaços gastos e a concentração, sem mexer nas listas de magias. */
    public void guardarGastos(PersonagemDnd5e personagem, MagiasDoPersonagem novas) {
        long id = personagem.getId();
        Map<EspacoUsado.Chave, EspacoUsado> gastosNoBanco = new HashMap<>();
        espacosUsados.findByChavePersonagemId(id).forEach(usado -> gastosNoBanco.put(usado.getChave(), usado));
        Map<EspacoUsado.Chave, Integer> gastos = new HashMap<>();
        novas.espacos().usados().forEach((circulo, usados) ->
                gastos.put(new EspacoUsado.Chave(id, novas.espacos().dePacto(), circulo), usados));
        novas.pacto().usados().forEach((circulo, usados) -> gastos.put(new EspacoUsado.Chave(id, true, circulo), usados));
        gastos.forEach((chave, usados) -> {
            if (usados == 0) {
                return;
            }
            EspacoUsado existente = gastosNoBanco.remove(chave);
            if (existente == null) {
                espacosUsados.save(new EspacoUsado(chave, usados));
            } else {
                existente.setUsados(usados);
            }
        });
        espacosUsados.deleteAll(gastosNoBanco.values());

        personagem.concentrarEm(novas.concentrandoEm());
    }

    private void manterOuCriar(Map<String, MagiaConhecida> noBanco, PersonagemDnd5e personagem, Conjuracao conjuracao,
                               String codigo, boolean truque) {
        if (noBanco.remove(codigo) == null) {
            conhecidas.save(new MagiaConhecida(personagem.getId(), conjuracao.codigoDaClasse(), codigo, truque));
        }
    }

    // ---------- Para desfazer um nível ----------

    /** Uma linha da lista de magias, como fica guardada ao subir de nível. */
    public record Aprendida(String classe, String magia, boolean truque) {
    }

    public List<Aprendida> aprendidas(PersonagemDnd5e personagem) {
        return conhecidas.findByChavePersonagemId(personagem.getId()).stream()
                .map(m -> new Aprendida(m.getClasse(), m.getMagia(), m.isTruque())).toList();
    }

    public void voltarA(PersonagemDnd5e personagem, List<Aprendida> antes) {
        List<MagiaConhecida> agora = conhecidas.findByChavePersonagemId(personagem.getId());
        conhecidas.deleteAll(agora.stream()
                .filter(m -> !antes.contains(new Aprendida(m.getClasse(), m.getMagia(), m.isTruque()))).toList());
        conhecidas.flush();
        antes.stream().filter(a -> agora.stream()
                        .noneMatch(m -> a.equals(new Aprendida(m.getClasse(), m.getMagia(), m.isTruque()))))
                .forEach(a -> conhecidas.save(new MagiaConhecida(personagem.getId(), a.classe(), a.magia(), a.truque())));
    }

    private static int nivelEm(PersonagemDnd5e personagem, Conjuracao conjuracao) {
        return personagem.nivelEm(conjuracao.codigoDaClasse());
    }

    private static List<Conjuracao> conjuracoes(PersonagemDnd5e personagem) {
        return personagem.getClasses().stream().flatMap(c -> Conjuracoes.da(c.classe()).stream()).toList();
    }

    private static Conjuracao conjuracaoDe(PersonagemDnd5e personagem, String classe) {
        return conjuracoes(personagem).stream().filter(c -> classe == null || c.codigoDaClasse().equals(classe)).findFirst()
                .orElseThrow(() -> new RegraVioladaException(List.of(personagem.nomeDasClasses() + " não conjura magias"
                        + (classe == null ? "" : " de " + classe))));
    }

    private MagiasDto mostrar(PersonagemDnd5e personagem, Conjuracao conjuracao, MagiasDoPersonagem magias) {
        MagiasConcedidas concedidas = concedidas(personagem, conjuracao);
        return mostrar(personagem, conjuracao, magias, concedidas, conteudos.magiasEmUso(codigos(magias, concedidas)));
    }

    private MagiasDto mostrar(PersonagemDnd5e personagem, Conjuracao conjuracao, MagiasDoPersonagem magias,
                              MagiasConcedidas concedidas, Map<String, Magia> catalogo) {
        // Os truques crescem com o nível do personagem; os limites, com o da classe
        int nivel = personagem.getNivel();
        int nivelNaClasse = nivelEm(personagem, conjuracao);
        Ficha ficha = personagens.calcularFicha(personagem);

        List<MagiasDto.EspacoDto> espacos = new ArrayList<>();
        for (int circulo = 1; circulo <= TabelaDeEspacos.CIRCULO_MAXIMO; circulo++) {
            int maximo = magias.espacos().maximoNo(circulo);
            if (maximo > 0) {
                espacos.add(new MagiasDto.EspacoDto(circulo, maximo, magias.espacos().disponiveisNo(circulo)));
            }
        }
        Function<Magia, MagiasDto.MagiaDto> paraDto = magia -> MagiasDto.MagiaDto.de(magia,
                formas(magia, magias, nivel, ficha.modificador(conjuracao.atributo())));
        Set<String> deCaracteristica = new HashSet<>(concedidas.sempre());
        concedidas.semEspaco().stream().filter(m -> !magias.magias().contains(m)).forEach(deCaracteristica::add);
        return new MagiasDto(personagem.getClasses().stream().filter(c -> Conjuracoes.da(c.classe()).isPresent())
                .map(c -> new Referencia(c.classe().codigo(), c.classe().nome())).toList(), conjuracao.codigoDaClasse(), conjuracao.atributo(),
                conjuracao.cd(ficha), conjuracao.bonusDeAtaque(ficha), conjuracao.prepara(),
                conjuracao.truquesNo(nivelNaClasse),
                Math.max(0, conjuracao.limiteDeMagias(nivelNaClasse, ficha.valores()) - concedidas.ocupadas()),
                emOrdem(magias.truques(), catalogo, paraDto), emOrdem(magias.magias().stream().filter(m -> !deCaracteristica.contains(m)).toList(), catalogo, paraDto),
                emOrdem(deCaracteristica, catalogo, paraDto), concedidas.semEspaco().stream().sorted().toList(),
                concedidas.naLista().stream().sorted().toList(),
                espacos, magias.espacos().dePacto(), pacto(magias.pacto()),
                conjuracao.espacosNo(nivelNaClasse).circuloMaisAlto(),
                magias.concentracao().map(catalogo::get).map(paraDto).orElse(null));
    }

    private static MagiasDto.EspacoDto pacto(Espacos pacto) {
        int circulo = pacto.circuloMaisAlto();
        return circulo == 0 ? null : new MagiasDto.EspacoDto(circulo, pacto.maximoNo(circulo), pacto.disponiveisNo(circulo));
    }

    /** O que a magia rola no círculo dela e em cada círculo maior que o personagem tem. */
    private static List<MagiasDto.FormaDto> formas(Magia magia, MagiasDoPersonagem magias, int nivel, int modificador) {
        List<MagiasDto.FormaDto> formas = new ArrayList<>();
        for (int circulo = magia.circulo(); circulo <= TabelaDeEspacos.CIRCULO_MAXIMO; circulo++) {
            boolean alcanca = circulo == magia.circulo() || (!magia.truque()
                    && magias.espacos().maximoNo(circulo) + magias.pacto().maximoNo(circulo) > 0);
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
