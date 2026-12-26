package br.com.flyrpg.op;

import br.com.flyrpg.comum.NaoEncontradoException;
import br.com.flyrpg.op.dto.AgenteDto;
import br.com.flyrpg.op.dto.AgenteNaListaDto;
import br.com.flyrpg.op.dto.PedidoDeAgente;
import br.com.flyrpg.op.dto.PedidosDoAgente.Descanso;
import br.com.flyrpg.op.dto.PedidosDoAgente.ItemNovo;
import br.com.flyrpg.op.dto.PedidosDoAgente.MudancaNoItem;
import br.com.flyrpg.op.dto.PedidosDoAgente.MudancaNosRecursos;
import br.com.flyrpg.op.dto.PreviaDoAgenteDto;
import br.com.flyrpg.personagem.PersonagemRepository;
import br.com.flyrpg.personagem.Personagens;
import br.com.flyrpg.regras.RegraVioladaException;
import br.com.flyrpg.regras.Sistema;
import br.com.flyrpg.regras.op.Agente;
import br.com.flyrpg.regras.op.Agente.ItemNaMochila;
import br.com.flyrpg.regras.op.ArmaDoAgente;
import br.com.flyrpg.regras.op.Atributos;
import br.com.flyrpg.regras.op.CalculadoraDoAgente;
import br.com.flyrpg.regras.op.Classe;
import br.com.flyrpg.regras.op.Condicao;
import br.com.flyrpg.regras.op.Condicoes;
import br.com.flyrpg.regras.op.CriacaoDeAgente;
import br.com.flyrpg.regras.op.Efeito;
import br.com.flyrpg.regras.op.FichaDoAgente;
import br.com.flyrpg.regras.op.HabilidadeDaClasse;
import br.com.flyrpg.regras.op.Interludio;
import br.com.flyrpg.regras.op.ItemDoAgente;
import br.com.flyrpg.regras.op.Livro;
import br.com.flyrpg.regras.op.OrigemDoAgente;
import br.com.flyrpg.regras.op.Pericia;
import br.com.flyrpg.regras.op.Recursos;
import br.com.flyrpg.regras.op.SubidaDeNex;
import br.com.flyrpg.regras.op.Treino;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.UnaryOperator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Cria o agente e muda a ficha dele. As contas são todas do motor de regras. */
@Service
public class AgenteService {

    /** Nem uma mochila cabe tanta coisa: protege o banco de um pedido em massa. */
    private static final int ITENS_NO_MAXIMO = 200;

    private final PersonagemRepository personagens;
    private final Personagens todos;
    private final Estante estante;

    public AgenteService(PersonagemRepository personagens, Personagens todos, Estante estante) {
        this.personagens = personagens;
        this.todos = todos;
        this.estante = estante;
    }

    // ---------- Criar ----------

    @Transactional
    public AgenteDto criar(long usuarioId, PedidoDeAgente pedido) {
        List<String> erros = new ArrayList<>();
        if (pedido.nome() == null || pedido.nome().isBlank()) {
            erros.add("Dê um nome ao agente");
        }
        Livro livro = estante.para(usuarioId);
        Agente agente;
        try {
            agente = CriacaoDeAgente.criar(paraRegras(pedido, livro), livro);
        } catch (RegraVioladaException e) {
            erros.addAll(e.erros());
            throw new RegraVioladaException(erros);
        }
        if (!erros.isEmpty()) {
            throw new RegraVioladaException(erros);
        }
        return guardar(usuarioId, pedido.nome().strip(), agente, List.of());
    }

    AgenteDto guardar(long usuarioId, String nome, Agente agente, List<Agente> anteriores) {
        return mostrar(personagens.saveAndFlush(new PersonagemOp(usuarioId, nome, agente, anteriores)));
    }

    /** O que já dá para calcular com o que foi escolhido até agora. Não grava nada. */
    public PreviaDoAgenteDto previa(long usuarioId, PedidoDeAgente pedido) {
        Livro livro = estante.para(usuarioId);
        Atributos atributos = pedido.atributos() == null ? new Atributos(1, 1, 1, 1, 1) : pedido.atributos();
        Optional<OrigemDoAgente> origem = Optional.ofNullable(pedido.origem()).flatMap(livro::origem);
        List<String> faltam = List.of();
        try {
            CriacaoDeAgente.criar(paraRegras(pedido, livro), livro);
        } catch (RegraVioladaException e) {
            faltam = e.erros();
        }
        boolean pedePoder = origem.stream().flatMap(o -> o.efeitos().stream())
                .anyMatch(e -> e.tipo() == Efeito.Tipo.SANIDADE_PELA_METADE);
        if (pedido.classe() == null) {
            return new PreviaDoAgenteDto(atributos.pontosQueSobram(), atributos.errosDaCriacao(), null, 0, 0, pedePoder, null, faltam);
        }
        CriacaoDeAgente.Pericias regras = CriacaoDeAgente.pericias(pedido.classe(),
                origem.orElse(new OrigemDoAgente(null, null, null, null, null, null)), atributos.intelecto());
        Map<Pericia, Treino> treinos = new EnumMap<>(Pericia.class);
        regras.daOrigem().forEach(p -> treinos.put(p, Treino.TREINADO));
        regras.daClasse().forEach(p -> treinos.put(p, Treino.TREINADO));
        if (pedido.pericias() != null) {
            pedido.pericias().forEach(p -> treinos.put(p, Treino.TREINADO));
        }
        Agente ate = new Agente(pedido.conceito(), pedido.classe(), 1, atributos, pedido.origem(), null, null, treinos,
                pedido.peritas(), List.of(), pedido.rituais(), itens(pedido, livro), 0, null, Set.of());
        return new PreviaDoAgenteDto(atributos.pontosQueSobram(), atributos.errosDaCriacao(), regras,
                pedido.classe() == Classe.ESPECIALISTA ? HabilidadeDaClasse.PERICIAS_DO_PERITO : 0,
                pedido.classe() == Classe.OCULTISTA ? CriacaoDeAgente.RITUAIS_NO_COMECO : 0, pedePoder,
                CalculadoraDoAgente.calcular(ate, livro), faltam);
    }

    private static CriacaoDeAgente.Pedido paraRegras(PedidoDeAgente p, Livro livro) {
        return new CriacaoDeAgente.Pedido(p.conceito(), p.atributos(), p.origem(), p.classe(), p.pericias(), p.peritas(),
                p.rituais(), p.poderParanormal(), itens(p, livro));
    }

    private static List<ItemNaMochila> itens(PedidoDeAgente pedido, Livro livro) {
        return pedido.itens().stream().map(i -> {
            ItemNaMochila novo = doCatalogo(i.codigo(), i.quantidade(), livro);
            return new ItemNaMochila(novo.id(), novo.codigo(), novo.nome(), novo.quantidade(), novo.espacos(),
                    novo.categoria(), novo.emUso(), i.pericia(), null);
        }).toList();
    }

    // ---------- Ver ----------

    @Transactional(readOnly = true)
    public List<AgenteNaListaDto> meus(long usuarioId) {
        return personagens.findByDonoIdAndSistemaOrderByNomeAsc(usuarioId, Sistema.OP).stream().map(PersonagemOp::de)
                .map(p -> MostradorDeAgente.naLista(p, estante.emUso(p))).toList();
    }

    @Transactional(readOnly = true)
    public AgenteDto ver(long id, long usuarioId) {
        return mostrar(doDono(id, usuarioId));
    }

    public AgenteDto mostrar(PersonagemOp personagem) {
        return MostradorDeAgente.mostrar(personagem, estante.emUso(personagem));
    }

    /** Como em {@link Personagens#doDono}. O personagem de outro sistema, aqui, não existe: 404. */
    @Transactional(readOnly = true)
    public PersonagemOp doDono(long id, long usuarioId) {
        return PersonagemOp.de(todos.doDono(id, usuarioId));
    }

    public FichaDoAgente calcular(PersonagemOp personagem) {
        return CalculadoraDoAgente.calcular(personagem.getFicha(), estante.emUso(personagem));
    }

    // ---------- PV, Sanidade, PE e condições ----------

    @Transactional
    public AgenteDto mudarRecursos(long id, long usuarioId, MudancaNosRecursos pedido) {
        PersonagemOp personagem = doDono(id, usuarioId);
        Recursos.Maximos max = calcular(personagem).maximos();
        return mudar(personagem, a -> a.comRecursos(aplicar(a.recursos(), pedido, max)));
    }

    static Recursos aplicar(Recursos r, MudancaNosRecursos pedido, Recursos.Maximos max) {
        int valor = pedido.valor();
        return switch (pedido.acao()) {
            case DANO -> r.sofrerDano(valor);
            case CURA -> r.curar(valor, max);
            case PV_TEMPORARIOS -> r.ganharPvTemporarios(valor);
            case PERDER_SANIDADE -> r.perderSanidade(valor);
            case RECUPERAR_SANIDADE -> r.recuperarSanidade(valor, max);
            case GASTAR_PE -> r.gastarPe(valor);
            case RECUPERAR_PE -> r.recuperarPe(valor, max);
            case COMECAR_TURNO -> r.comecarTurno();
            case ESTABILIZAR -> r.estabilizar();
            case ACALMAR -> r.acalmar();
            case FIM_DA_CENA -> r.acabarACena();
        };
    }

    @Transactional
    public AgenteDto aplicarCondicao(long id, long usuarioId, Condicao condicao) {
        return mudar(doDono(id, usuarioId), a -> a.comCondicoes(new Condicoes(a.condicoes()).aplicar(condicao).marcadas()));
    }

    @Transactional
    public AgenteDto removerCondicao(long id, long usuarioId, Condicao condicao) {
        return mudar(doDono(id, usuarioId), a -> a.comCondicoes(new Condicoes(a.condicoes()).remover(condicao).marcadas()));
    }

    @Transactional
    public AgenteDto descansar(long id, long usuarioId, Descanso pedido) {
        if (pedido.acoes().isEmpty()) {
            throw new RegraVioladaException(List.of("Escolha dormir, relaxar ou os dois"));
        }
        PersonagemOp personagem = doDono(id, usuarioId);
        FichaDoAgente ficha = calcular(personagem);
        return mudar(personagem, a -> a.comRecursos(Interludio.descansar(a.recursos(), ficha.maximos(), ficha.limiteDePe(),
                pedido.acoes(), pedido.conforto(), pedido.relaxando())));
    }

    // ---------- Itens e prestígio ----------

    @Transactional
    public AgenteDto porItem(long id, long usuarioId, ItemNovo pedido) {
        PersonagemOp personagem = doDono(id, usuarioId);
        ItemNaMochila novo;
        if (pedido.codigo() != null && !pedido.codigo().isBlank()) {
            novo = doCatalogo(pedido.codigo(), pedido.quantidade(), estante.para(usuarioId));
        } else if (pedido.nome() != null && !pedido.nome().isBlank()) {
            novo = new ItemNaMochila(novoId(), null, pedido.nome().strip(), pedido.quantidade(), pedido.espacos(),
                    pedido.categoria(), false, null, null);
        } else {
            throw new RegraVioladaException(List.of("Escolha um item ou escreva o nome"));
        }
        if (personagem.getFicha().itens().size() >= ITENS_NO_MAXIMO) {
            throw new RegraVioladaException(List.of("Já são itens demais: tire algum antes"));
        }
        return mudar(personagem, a -> {
            List<ItemNaMochila> itens = new ArrayList<>(a.itens());
            itens.add(novo);
            return a.comItens(itens);
        });
    }

    /** Armas, proteções e o que tem efeito já entram em uso: é o que se espera de quem pega. */
    static ItemNaMochila doCatalogo(String codigo, int quantidade, Livro livro) {
        Optional<ArmaDoAgente> arma = livro.arma(codigo);
        if (arma.isPresent()) {
            ArmaDoAgente a = arma.get();
            return new ItemNaMochila(novoId(), codigo, a.nome(), quantidade, a.espacos(), a.categoria(), true, null, null);
        }
        ItemDoAgente i = livro.item(codigo).orElseThrow(() -> new RegraVioladaException(List.of("Esse item não existe")));
        return new ItemNaMochila(novoId(), codigo, i.nome(), quantidade, i.espacos(), i.categoria(),
                !i.efeitos().isEmpty() || i.ajudaNumaPericia(), null, null);
    }

    @Transactional
    public AgenteDto mudarItem(long id, long usuarioId, String item, MudancaNoItem pedido) {
        PersonagemOp personagem = doDono(id, usuarioId);
        doAgente(personagem, item);
        if (pedido.pericia() == Pericia.LUTA || pedido.pericia() == Pericia.PONTARIA) {
            throw new RegraVioladaException(List.of("Esse item não ajuda em Luta nem Pontaria"));
        }
        return mudar(personagem, a -> a.comItens(a.itens().stream().map(i -> !i.id().equals(item) ? i
                : new ItemNaMochila(i.id(), i.codigo(), i.nome(),
                        pedido.quantidade() == null ? i.quantidade() : pedido.quantidade(), i.espacos(), i.categoria(),
                        pedido.emUso() == null ? i.emUso() : pedido.emUso(),
                        pedido.pericia() == null ? i.pericia() : pedido.pericia(),
                        pedido.nota() == null ? i.nota() : pedido.nota().isBlank() ? null : pedido.nota().strip())).toList()));
    }

    @Transactional
    public AgenteDto tirarItem(long id, long usuarioId, String item) {
        PersonagemOp personagem = doDono(id, usuarioId);
        doAgente(personagem, item);
        return mudar(personagem, a -> a.comItens(a.itens().stream().filter(i -> !i.id().equals(item)).toList()));
    }

    private static void doAgente(PersonagemOp personagem, String item) {
        if (personagem.getFicha().itens().stream().noneMatch(i -> i.id().equals(item))) {
            throw new NaoEncontradoException("Esse item não está com o agente");
        }
    }

    @Transactional
    public AgenteDto mudarPrestigio(long id, long usuarioId, int pontos) {
        return mudar(doDono(id, usuarioId), a -> a.comPrestigio(pontos));
    }

    // ---------- NEX ----------

    @Transactional
    public AgenteDto subir(long id, long usuarioId, SubidaDeNex.Pedido pedido) {
        PersonagemOp personagem = doDono(id, usuarioId);
        personagem.subir(SubidaDeNex.subir(personagem.getFicha(), pedido, estante.para(usuarioId, personagem)));
        return mostrar(personagem);
    }

    @Transactional(readOnly = true)
    public SubidaDeNex.Opcoes opcoesDoNex(long id, long usuarioId) {
        PersonagemOp personagem = doDono(id, usuarioId);
        return SubidaDeNex.opcoes(personagem.getFicha(), estante.para(usuarioId, personagem));
    }

    /** Volta as escolhas do último passo. Os itens, o prestígio e as condições ficam como estão agora. */
    @Transactional
    public AgenteDto desfazerNex(long id, long usuarioId) {
        PersonagemOp personagem = doDono(id, usuarioId);
        if (personagem.getAnteriores().isEmpty()) {
            throw new RegraVioladaException(List.of("Não há NEX para desfazer"));
        }
        Livro livro = estante.emUso(personagem);
        Agente agora = personagem.getFicha();
        Agente volta = personagem.getAnteriores().getLast();
        // Se o passo foi um que o mestre deu, ele volta a estar para escolher
        int liberado = agora.nexLiberado() + (volta.nexLiberado() > 0 ? 1 : 0);
        Agente antes = volta.comItens(agora.itens()).comPrestigio(agora.prestigio()).comCondicoes(agora.condicoes())
                .comNexLiberado(liberado);
        personagem.desfazer(antes.comRecursos(agora.recursos().comNovosMaximos(
                CalculadoraDoAgente.calcular(agora, livro).maximos(), CalculadoraDoAgente.calcular(antes, livro).maximos())));
        return mostrar(personagem);
    }

    // ---------- Por dentro ----------

    /** Um item, um poder ou uma condição podem mudar os máximos: o que resta acompanha. */
    AgenteDto mudar(PersonagemOp personagem, UnaryOperator<Agente> mudanca) {
        Livro livro = estante.emUso(personagem);
        Agente antes = personagem.getFicha();
        personagem.mudar(mudanca.apply(antes));
        // O item novo pode ser de um conteúdo que a ficha ainda não usava
        Livro depois = estante.emUso(personagem);
        Recursos.Maximos eram = CalculadoraDoAgente.calcular(antes, livro).maximos();
        Recursos.Maximos sao = CalculadoraDoAgente.calcular(personagem.getFicha(), depois).maximos();
        if (!eram.equals(sao)) {
            personagem.mudar(personagem.getFicha().comRecursos(personagem.getFicha().recursos().comNovosMaximos(eram, sao)));
        }
        return MostradorDeAgente.mostrar(personagem, depois);
    }

    static String novoId() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
